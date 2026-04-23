package com.anbei.pile.handler.impl;

import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.codec.FrameCodec;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.FrameHandler;
import com.anbei.pile.model.Frame;
import com.anbei.pile.service.PileService;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/10/21 21:09
 */

@Slf4j
@Component
public class HeartbeatFrameHandler implements FrameHandler {
    @Autowired
    private PileService pileService;
    @Autowired
    private DataConverter converter;
    @Autowired
    private FrameCodec codec; // 新增注入
    @Override
    public byte getFrameType() {
        return FrameType.HEARTBEAT_REQUEST;
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] body = frame.getBody();
        if (body == null || body.length < 9) {
            log.warn("心跳帧数据长度不足");
            return;
        }
        String pileId = converter.toBcd(frame.getBody(), 0, 7);
        String gunNo = converter.toBcd(frame.getBody(), 7, 1);
        String status = converter.toBcd(frame.getBody(), 8, 1);
        pileService.updateHeartbeat(pileId,Integer.valueOf(gunNo),status);

        // 回复0x04
        Frame response = new Frame();
        response.setSequence(frame.getSequence());
        response.setFrameType(FrameType.HEARTBEAT_RESPONSE);

        byte[] respBody = new byte[9];
        System.arraycopy(body, 0, respBody, 0, 8);
        respBody[8] = 0x00;
        response.setBody(respBody);

        ctx.writeAndFlush(Unpooled.wrappedBuffer(codec.encode(response)));
    }
}