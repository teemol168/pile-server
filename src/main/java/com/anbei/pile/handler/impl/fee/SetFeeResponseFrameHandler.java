package com.anbei.pile.handler.impl.fee;

import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.FrameHandler;
import com.anbei.pile.model.Frame;
import com.anbei.pile.service.ChargeService;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/10/21 21:11
 */
@Slf4j
@Component
public class SetFeeResponseFrameHandler implements FrameHandler {
    @Autowired
    private ChargeService chargeService;
    @Autowired
    private DataConverter converter;

    @Override
    public byte getFrameType() {
        return FrameType.SET_FEE_STRATEGY_RESPONSE;
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] body = frame.getBody();
        if (body == null || body.length < 8) {
            log.warn("充电停止帧数据长度不足");
            return;
        }
        int offset = 0;

        String pileCode = converter.toBcd(body, offset, 7).trim();
        offset += 7;

        int result = (body[offset] & 0xFF) % 10; // 0x01 成功，0x00 失败


        log.info("设置计费模型回复: pileCode={},result={}", pileCode, result == 1 ? "成功" : "失败");

        // TODO: 业务处理
        // if (result == 1) { 启动成功，更新订单状态 }
        // else { 启动失败，记录原因，通知用户 }
    }
    /**
     * 失败原因枚举
     */
    public enum FailReason {
        NONE(0x00, "无"),
        CODE_MISMATCH(0x01, "设备编号不匹配"),
        GUN_CHARGING(0x02, "枪未处于充电状态"),
        DEVICE_FAULT(0x03, "其它");

        private final int code;
        private final String message;

        FailReason(int code, String message) {
            this.code = code;
            this.message = message;
        }

        public int getCode() { return code; }
        public String getMessage() { return message; }

        public static SetFeeResponseFrameHandler.FailReason of(int code) {
            for (SetFeeResponseFrameHandler.FailReason r : values()) {
                if (r.code == code) return r;
            }
            return NONE;
        }
    }
}