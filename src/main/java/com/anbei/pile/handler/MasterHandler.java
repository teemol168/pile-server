package com.anbei.pile.handler;

import com.anbei.pile.codec.FrameCodec;
import com.anbei.pile.constant.ChannelAttributeConstant;
import com.anbei.pile.model.Frame;
import com.anbei.pile.service.PileService;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.util.AttributeKey;
import lombok.extern.slf4j.Slf4j;

/**
 * @author shuzhong
 * @Description 主处理器，负责调用其它 handler
 * @createTime 2025/10/21 21:15
 */

@Slf4j
public class MasterHandler extends SimpleChannelInboundHandler<ByteBuf> {
    private final FrameCodec codec;
    private final FrameHandlerRegistry registry;
    private PileService pileService;

    public MasterHandler(FrameCodec codec, FrameHandlerRegistry registry, PileService pileService) {
        this.codec = codec;
        this.registry = registry;
        this.pileService = pileService;
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        log.info("新连接建立: {}", ctx.channel().remoteAddress());
        super.channelActive(ctx);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        log.info("连接断开: {}", ctx.channel().remoteAddress());
        // 清理相关资源
        String pileCode = (String) ctx.channel().attr(ChannelAttributeConstant.PILE_CODE).get();
        if (pileCode != null) {
            pileService.markOffline(pileCode);  // 内部会调用 unregister()
            log.info("🔌 桩 {} 断开连接", pileCode);
        } else {
            log.warn("🔌 未知桩连接断开: {}", ctx.channel().id());
        }
        super.channelInactive(ctx);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, ByteBuf msg) {
        Frame frame = codec.decode(msg);
        if (frame == null) {
            log.warn("收到非法帧,{}", ctx.channel().remoteAddress());
            return;
        }

        log.info("Received frame from {}: FrameType=0x{}, Sequence={},, length={}",
                ctx.channel().remoteAddress(), String.format("%02X", frame.getFrameType()), frame.getSequence(),frame.getLength());

        FrameHandler handler = registry.getHandler(frame.getFrameType());
        if (handler == null) {
            log.warn("No handler for FrameType: 0x{}", String.format("%02X", frame.getFrameType()));
            return;
        }

        handler.handle(frame, ctx);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.error("连接异常,关闭连接: {}", ctx.channel().remoteAddress(), cause);
        ctx.close();
    }
}