package com.anbei.pile.handler;

import com.anbei.pile.model.Frame;
import io.netty.channel.ChannelHandlerContext;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/10/21 21:10
 */
public interface FrameHandler {
    byte getFrameType();
    void handle(Frame frame, ChannelHandlerContext ctx);
}