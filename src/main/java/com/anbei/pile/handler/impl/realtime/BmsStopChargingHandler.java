package com.anbei.pile.handler.impl.realtime;

import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.FrameHandler;
import com.anbei.pile.handler.impl.realtime.model.BmsStopData;
import com.anbei.pile.model.Frame;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/8 14:21
 */
@Slf4j
@Component
public class BmsStopChargingHandler implements FrameHandler {

    @Autowired
    private DataConverter converter;

    @Override
    public byte getFrameType() {
        return FrameType.BMS_STOP_REPORT; // 0x1D
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] body = frame.getBody();
        if (body.length < 28) {
            log.warn("7.7 BMS中止报文长度不足: {}", body.length);
            return;
        }

        BmsStopData data = parseBmsStop(body);

        log.warn("BMS中止充电！交易号={} 桩={} 枪={} 原因={}",
                data.getTransactionId(),
                data.getPileCode(),
                data.getGunNo(),
                data.getAllReasons());

        // 强制结束订单 + 告警 + 记录
//        orderService.forceStop(data.getTransactionId(), "BMS中止: " + data.getAllReasons());
    }

    private BmsStopData parseBmsStop(byte[] body) {
        BmsStopData data = new BmsStopData();
        int offset = 0;

        data.setTransactionId(converter.toBcd(body, offset, 16)); offset += 16;
        data.setPileCode(converter.toBcd(body, offset, 7));       offset += 7;
        data.setGunNo((body[offset++] & 0xFF) % 10);

        // 1. BMS中止原因（1字节）
        int stopReasonByte = body[offset++] & 0xFF;
        for (BmsStopData.BmsStopReason r : BmsStopData.BmsStopReason.values()) {
            if ((stopReasonByte & r.getMask()) == r.getMask()) {
                data.addStopReason(r.getDesc());
            }
        }

        // 2. 故障原因（2字节，小端）
        int faultReason = ((body[offset + 1] & 0xFF) << 8) | (body[offset] & 0xFF);
        offset += 2;
        for (BmsStopData.BmsFaultReason f : BmsStopData.BmsFaultReason.values()) {
            if ((faultReason & f.getMask()) == f.getMask()) {
                data.addFaultReason(f.getDesc());
            }
        }

        // 3. 错误原因（1字节）
        int errorReasonByte = body[offset++] & 0xFF;
        for (BmsStopData.BmsErrorReason e : BmsStopData.BmsErrorReason.values()) {
            if ((errorReasonByte & e.getMask()) == e.getMask()) {
                data.addErrorReason(e.getDesc());
            }
        }

        return data;
    }
}