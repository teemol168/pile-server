package com.anbei.pile.handler.impl.realtime;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/4 19:24
 */
import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.FrameHandler;
import com.anbei.pile.model.Frame;
import com.anbei.pile.model.realtime.ChargeErrorData;
import com.anbei.pile.service.ChargeService;
import com.anbei.pile.service.RealTimeService;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 7.6 错误报文（0x1B）—— 消息体 32 字节
 */
@Slf4j
@Component
public class ErrorFrameHandler implements FrameHandler {

    @Autowired
    private RealTimeService realTimeService;
    @Autowired
    private DataConverter converter;

    @Override
    public byte getFrameType() {
        return FrameType.ERROR_PILE_BMS_REPORT; // 0x1B
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] body = frame.getBody(); // 消息体 = 32 字节
        if (body == null || body.length < 32) {
            log.warn("7.6 错误报文体长度不足: {}", body == null ? 0 : body.length);
            return;
        }

        ChargeErrorData data = parseErrorBody(body);
        log.warn("充电错误告警: pileCode={}, gunNo={}, transactionId={}, errors={}",
                data.getPileCode(), data.getGunNo(), data.getTransactionId(), data.getErrorMessages());

        if (data.hasCriticalError()) {
            realTimeService.forceStopCharge(data);
        }
        realTimeService.saveErrorLog(data);
    }

    private ChargeErrorData parseErrorBody(byte[] body) {
        ChargeErrorData data = new ChargeErrorData();
        int offset = 0;

        // 1. 交易流水号 BCD 16
        data.setTransactionId(converter.toBcd(body, offset, 16).trim());
        offset += 16;

        // 2. 桩编号 BCD 7
        data.setPileCode(converter.toBcd(body, offset, 7).trim());
        offset += 7;

        // 3. 枪号 BCD 1
        data.setGunNo((body[offset] & 0xFF) % 10);
        offset += 1;

        // 4. 错误位图 BIN 8 字节（64 位）
        List<String> errors = parseErrorBits(body, offset);
        data.setErrorMessages(errors);

        return data;
    }

    /**
     * 解析 8 字节错误位图（64 位）
     */
    private List<String> parseErrorBits(byte[] body, int start) {
        List<String> errors = new ArrayList<>();

        // 每个错误项：bit 位置 + 描述 + 状态
        ErrorBit[] bits = {
                // 序号 4-6
                new ErrorBit(0,  "接收 SPN2560=0x00 的充电机辨识报文超时"),
                new ErrorBit(2,  "接收 SPN2560=0xAA 的充电机辨识报文超时"),
                // 4~7: 预留

                // 序号 7-9
                new ErrorBit(8,  "接收充电机的时间同步和最大输出能力报文超时"),
                new ErrorBit(10, "接收充电机完成充电准备报文超时"),
                // 12~15: 预留

                // 序号 10-12
                new ErrorBit(16, "接收充电机充电状态报文超时"),
                new ErrorBit(18, "接收充电机中止充电报文超时"),
                // 20~23: 预留

                // 序号 13-14
                new ErrorBit(24, "接收充电机充电统计报文超时"),
                // 26~31: BMS 其他（6位）

                // 序号 15-16
                new ErrorBit(32, "接收 BMS 和车辆的辨识报文超时"),
                // 34~39: 预留（6位）

                // 序号 17-19
                new ErrorBit(40, "接收电池充电参数报文超时"),
                new ErrorBit(42, "接收 BMS 完成充电准备报文超时"),
                // 44~47: 预留（4位）

                // 序号 20-23
                new ErrorBit(48, "接收电池充电总状态报文超时"),
                new ErrorBit(50, "接收电池充电要求报文超时"),
                new ErrorBit(52, "接收 BMS 中止充电报文超时"),
                // 54~55: 预留（2位）

                // 序号 24-25
                new ErrorBit(56, "接收 BMS 充电统计报文超时")
                // 58~63: 充电机其他（6位）
        };

        for (ErrorBit bit : bits) {
            int byteIdx = start + (bit.bit / 8);
            int bitInByte = bit.bit % 8;
            if (byteIdx >= body.length) continue;

            int b = body[byteIdx] & 0xFF;
            int state = (b >> bitInByte) & 0b11;

            if (state == 0b01) {
                errors.add(bit.desc + " [超时]");
            } else if (state == 0b10) {
                errors.add(bit.desc + " [不可信]");
            }
        }

        return errors;
    }

    // 内部类：错误位定义
    private static class ErrorBit {
        int bit;      // 全局 bit 位置（0~63）
        String desc;

        ErrorBit(int bit, String desc) {
            this.bit = bit;
            this.desc = desc;
        }
    }
}