package com.anbei.pile.handler.impl.fee;
import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.codec.FrameCodec;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.FrameHandler;
import com.anbei.pile.model.Frame;
import com.anbei.pile.model.fee.FeeEnum;
import com.anbei.pile.model.fee.TradeRecord;
import com.anbei.pile.model.fee.TimeSlotBill;
import com.anbei.pile.service.BillService;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * @author shuzhong
 * @Description 8.7 交易记录（0x3B）
 * @createTime 2025/11/4 19:56
 */

@Slf4j
@Component
public class TradeRecordFrameHandler implements FrameHandler {

    @Autowired
    private BillService billService;
    @Autowired
    private DataConverter converter;
    @Autowired
    private FrameCodec codec;

    @Override
    public byte getFrameType() {
        return FrameType.TRADE_RECORD_REPORT; // 0x3B
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] body = frame.getBody();
        if (body == null || body.length < 158) {
            sendResponse(frame, ctx,null, (byte) 0x01); // 长度错误
            return;
        }
        TradeRecord record= null;
        try {
            record = parseTradeRecord(body);
            log.info("收到交易账单: {}，总金额={}元", record.getTransactionId(), record.getTotalAmount());

            // 1. 业务处理（入库、结算）
            billService.processTradeRecord(record);

            // 2. 直接响应成功
            sendResponse(frame, ctx, record.getTransactionId(),(byte) 0x00);

        } catch (Exception e) {
            log.error("解析账单失败: {}", e.getMessage(), e);
            sendResponse(frame, ctx,record!=null ? record.getTransactionId() : null, (byte) 0xFF); // 解析失败
        }
    }

    private void sendResponse(Frame request, ChannelHandlerContext ctx, String transactionId, byte result) {
        Frame response = new Frame();
        response.setSequence(request.getSequence());
        response.setFrameType(FrameType.TRADE_RECORD_RESPONSE);
        response.setEncryptFlag((byte) 0x00);

        // 响应体：交易流水号（BCD 16） + 结果（1字节：0x00 成功）
        byte[] respBody = new byte[17];
        byte[] idBytes = converter.fromBcd(transactionId, 16);
        System.arraycopy(idBytes, 0, respBody, 0, 16);
        respBody[16] = result; // 成功

        response.setBody(respBody);

        ctx.writeAndFlush(Unpooled.wrappedBuffer(codec.encode(response)));
        log.info("账单上传成功应答: {}", transactionId);
    }

    private TradeRecord parseTradeRecord(byte[] body) {
        TradeRecord record = new TradeRecord();
        int offset = 0;

        // 1. 交易流水号 BCD 16
        record.setTransactionId(converter.toBcd(body, offset, 16).trim());
        offset += 16;

        // 2. 桩编号 BCD 7
        record.setPileCode(converter.toBcd(body, offset, 7).trim());
        offset += 7;

        // 3. 枪号 BCD 1
        record.setGunNo((body[offset] & 0xFF) % 10);
        offset += 1;

        // 4. 开始时间 CP56Time2a
        record.setStartTime(converter.toCp56Time2a(body, offset));
        offset += 7;

        // 5. 结束时间 CP56Time2a
        record.setEndTime(converter.toCp56Time2a(body, offset));
        offset += 7;

        // 6-21. 四段分时电量
        record.setTip(parseTimeSlot(body, offset));     offset += 16;
        record.setPeak(parseTimeSlot(body, offset));    offset += 16;
        record.setFlat(parseTimeSlot(body, offset));    offset += 16;
        record.setValley(parseTimeSlot(body, offset));  offset += 16;

        // 22. 电表总起值 BIN 5 → ×0.0001
        record.setMeterStart(converter.toBin(body, offset, 5, 0.0001));
        offset += 5;

        // 23. 电表总止值 BIN 5 → ×0.0001
        record.setMeterEnd(converter.toBin(body, offset, 5, 0.0001));
        offset += 5;

        // 24. 总电量 BIN 4 → ×0.0001
        record.setTotalEnergy(converter.toBin(body, offset, 4, 0.0001));
        offset += 4;

        // 25. 计损总电量 BIN 4 → ×0.0001
        record.setTotalLossEnergy(converter.toBin(body, offset, 4, 0.0001));
        offset += 4;

        // 26. 消费金额 BIN 4 → ×0.0001
        record.setTotalAmount(converter.toBinBigDecimal(body, offset, 4, 0.0001));
        offset += 4;

        // 27. VIN 码 ASCII 17
        record.setVin(new String(body, offset, 17, StandardCharsets.US_ASCII).trim());
        offset += 17;

        // 28. 交易标识 BIN 1
        record.setTradeFlag(FeeEnum.TradeFlag.of(body[offset] & 0xFF));
        offset += 1;

        // 29. 交易时间 CP56Time2a
        record.setTradeTime(converter.toCp56Time2a(body, offset));
        offset += 7;

        // 30. 停止原因 BIN 1
        record.setStopReason(FeeEnum.StopReason.of(body[offset] & 0xFF));
        offset += 1;

        // 31. 物理卡号 BIN 8 → Hex
        record.setCardNo(converter.bytesToHex(body, offset, 8));

        return record;
    }

    private TimeSlotBill parseTimeSlot(byte[] body, int offset) {
        TimeSlotBill slot = new TimeSlotBill();
        slot.setUnitPrice(converter.toBin(body, offset, 4, 0.00001));     // 单价 ×0.00001
        slot.setEnergy(converter.toBin(body, offset + 4, 4, 0.0001));     // 电量 ×0.0001
        slot.setLossEnergy(converter.toBin(body, offset + 8, 4, 0.0001)); // 计损 ×0.0001
        slot.setAmount(converter.toBin(body, offset + 12, 4, 0.0001));    // 金额 ×0.0001
        return slot;
    }

}