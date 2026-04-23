package com.anbei.pile.handler;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;

import java.util.List;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/10 16:13
 */
public class FrameStartValidator extends ByteToMessageDecoder {
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) {
        while (true) {
            if (in.readableBytes() < 4) break; // 连起始+长度+CRC 都不够

            // 必须以 0x68 开头
            if (in.getUnsignedByte(in.readerIndex()) != 0x68) {
                in.skipBytes(1); // 跳过一个垃圾字节
                continue;
            }

            // 读长度字段
            int len = in.getUnsignedByte(in.readerIndex() + 1);
            if (len < 4 || len > 200) { // 数据域长度合法性
                in.skipBytes(1);
                continue;
            }

            int frameLen = len + 4;
            if (in.readableBytes() < frameLen) break; // 等够再读

            // 提取一帧
            ByteBuf frame = in.readRetainedSlice(frameLen);
            out.add(frame);
        }
    }
}