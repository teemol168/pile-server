package com.anbei.pile.handler.impl.charge;

import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.codec.FrameCodec;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.FrameHandler;
import com.anbei.pile.model.Frame;
import com.anbei.pile.service.ChargeService;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/10/21 21:35
 */
@Slf4j
@Component
public class ChargeStartResponseFrameHandler implements FrameHandler {
    @Autowired
    private ChargeService chargeService;
    @Autowired
    private DataConverter converter;


    @Override
    public byte getFrameType() {
        return FrameType.CHARGE_START_RESPONSE_FLATFORM;
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] body = frame.getBody();
        if (body == null || body.length < 26) { // 16+7+1+1+1 = 26
            log.warn("8.4 启动回复帧体长度不足: {}", body == null ? 0 : body.length);
            return;
        }

        int offset = 0;

        // 1. 交易流水号 BCD 16字节
        String transactionId = converter.toBcd(body, offset, 16).trim();
        offset += 16;

        // 2. 桩编号 BCD 7字节
        String pileCode = converter.toBcd(body, offset, 7).trim();
        offset += 7;

        // 3. 枪号 BCD 1字节
        int gunNo = (body[offset] & 0xFF) % 10; // BCD 低4位
        offset += 1;

        // 4. 启动结果 BCD 1字节
        int result = (body[offset] & 0xFF) % 10; // 0x01 成功，0x00 失败
        offset += 1;

        // 5. 失败原因 BIN 1字节
        int failReason = body[offset] & 0xFF;

        // 解析失败原因
        String failMsg = FailReason.of(failReason).getMessage();

        log.info("远程启动回复: pileCode={}, gunNo={}, transactionId={}, result={}, failReason={} ({})",
                pileCode, gunNo, transactionId,
                result == 1 ? "成功" : "失败",
                failReason, failMsg);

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
        GUN_CHARGING(0x02, "枪已在充电"),
        DEVICE_FAULT(0x03, "设备故障"),
        OFFLINE(0x04, "设备离线"),
        NO_GUN(0x05, "未插枪");

        private final int code;
        private final String message;

        FailReason(int code, String message) {
            this.code = code;
            this.message = message;
        }

        public int getCode() { return code; }
        public String getMessage() { return message; }

        public static FailReason of(int code) {
            for (FailReason r : values()) {
                if (r.code == code) return r;
            }
            return NONE;
        }
    }
}