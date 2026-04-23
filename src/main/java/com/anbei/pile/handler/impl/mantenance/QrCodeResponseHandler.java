package com.anbei.pile.handler.impl.mantenance;

import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.FrameHandler;
import com.anbei.pile.model.Frame;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/11 19:41
 */
@Slf4j
@Component
public class QrCodeResponseHandler implements FrameHandler {

    @Autowired
    private DataConverter converter;

    @Override
    public byte getFrameType() {
        return FrameType.SET_QR_CODE_RESPONSE; // 0xF1
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] body = frame.getBody();
        if (body == null || body.length < 8) {
            log.warn("0xF1 二维码应答报文过短: {}", body == null ? 0 : body.length);
            return;
        }

        String pileCode = converter.toBcd(body, 0, 7).trim();
        boolean success = (body[7] & 0xFF) == 0x00;

        log.info("二维码下发应答 → 桩:{} 结果:{}", pileCode, success ? "成功" : "失败");

        // TODO: 记录下发结果、告警、重试
    }
}