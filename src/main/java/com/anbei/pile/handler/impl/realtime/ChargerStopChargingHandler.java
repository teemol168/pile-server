package com.anbei.pile.handler.impl.realtime;

import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.FrameHandler;
import com.anbei.pile.handler.impl.realtime.model.ChargerStopData;
import com.anbei.pile.model.Frame;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author shuzhong
 * @Description 充电桩与 BMS 充电阶段充电机中止报文
 * [发送方] + [阶段] + [事件] + [方向]
 * @createTime 2025/11/8 14:01
 */

@Component
@Slf4j
public class ChargerStopChargingHandler implements FrameHandler {

    @Autowired
    private DataConverter converter;

    @Override
    public byte getFrameType() {
        return FrameType.CHARGE_STOP_REPORT; // 0x21
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] body = frame.getBody();
        if (body.length < 28) {
            log.warn("7.8 充电机中止报文长度不足: {}", body.length);
            return;
        }

        ChargerStopData data = parseChargerStop(body);

        log.warn("充电机中止充电！交易号={} 桩={} 枪={} 原因={}",
                data.getTransactionId(),
                data.getPileCode(),
                data.getGunNo(),
                data.getStopReasons());

        // TODO: 触发订单强制结束 + 推送告警 + 记录故障日志
//        orderService.forceStop(data.getTransactionId(), "充电机中止: " + data.getAllReasons());
    }

    private ChargerStopData parseChargerStop(byte[] body) {
        ChargerStopData data = new ChargerStopData();
        int offset = 0;

        data.setTransactionId(converter.toBcd(body, offset, 16)); offset += 16;
        data.setPileCode(converter.toBcd(body, offset, 7));       offset += 7;
        data.setGunNo((body[offset++] & 0xFF) % 10);

        // 1. 充电机中止原因（1字节）
        int stopReasonByte = body[offset++] & 0xFF;
        for (ChargerStopData.ChargerStopReason r : ChargerStopData.ChargerStopReason.values()) {
            if ((stopReasonByte & r.getMask()) == r.getMask()) {
                data.addStopReason(r.getDesc());
            }
        }

        // 2. 故障原因（2字节）
        int faultReason = ((body[offset + 1] & 0xFF) << 8) | (body[offset] & 0xFF);
        offset += 2;
        for (ChargerStopData.ChargerFaultReason f : ChargerStopData.ChargerFaultReason.values()) {
            if ((faultReason & f.getMask()) == f.getMask()) {
                data.addFaultReason(f.getDesc());
            }
        }

        // 3. 错误原因（1字节）
        int errorReasonByte = body[offset++] & 0xFF;
        for (ChargerStopData.ChargerErrorReason e : ChargerStopData.ChargerErrorReason.values()) {
            if ((errorReasonByte & e.getMask()) == e.getMask()) {
                data.addErrorReason(e.getDesc());
            }
        }

        return data;
    }


}