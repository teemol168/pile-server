package com.anbei.pile.handler.netty;

import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.codec.FrameCodec;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.model.Frame;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/10 13:20
 */
public class TestLengthFieldBasedFrameDecoder {
    public static void main(String[] args) {
//        testoffset0withHeader();

//        testLengthIncludedAll();
        testPile();
    }

    public static void testPile() {
        EmbeddedChannel channel = new EmbeddedChannel(
                new LengthFieldBasedFrameDecoder(256, 1, 1, 2, 0),
                new LoggingHandler(LogLevel.DEBUG),
                new MyHanlder()
        );
        byte[] body = new byte[]{0x55,0x03,0x14,0x12,0x78,0x23,0x05,0x00};
        Frame frame = Frame.builder()
                .sequence((short) 1)
                .encryptFlag(FrameType.ENCRYPT_NONE)
                .frameType(FrameType.LOGIN_RESPONSE)
                .body(body).build();
        ByteBuf buffer = ByteBufAllocator.DEFAULT.buffer();
        buffer.writeBytes(new FrameCodec().encode(frame));
        channel.writeInbound(buffer);
    }

    public static void testoffset0withHeader() {
        EmbeddedChannel channel = new EmbeddedChannel(
                new LengthFieldBasedFrameDecoder(1024, 0, 2, 0, 0),
                new LoggingHandler(LogLevel.DEBUG),
                new MyHanlder()
        );
        ByteBuf buffer = ByteBufAllocator.DEFAULT.buffer();
        buffer.writeBytes(new byte[]{0x00, 0x0c});
        buffer.writeBytes("HELLO, WORLD".getBytes());
        channel.writeInbound(buffer);

    }

    public static void testLengthIncludedAll() {
        EmbeddedChannel channel = new EmbeddedChannel(
                new LengthFieldBasedFrameDecoder(1024, 0, 2, -2, 0),
                new LoggingHandler(LogLevel.DEBUG),
                new MyHanlder()
        );

        ByteBuf buffer = ByteBufAllocator.DEFAULT.buffer();
        buffer.writeBytes(new byte[]{0x00, 0x0E});
        buffer.writeBytes("HELLO, WORLD".getBytes());
        channel.writeInbound(buffer);
    }

    //长度字段为 3字节 且位于长度为 5 的标头末尾，不剥离标头
    public static void testoffset1() {
        EmbeddedChannel channel = new EmbeddedChannel(
                new LengthFieldBasedFrameDecoder(1024, 2, 3, 0, 0),
                new LoggingHandler(LogLevel.DEBUG),
                new MyHanlder()
        );

        ByteBuf buffer = ByteBufAllocator.DEFAULT.buffer();
        buffer.writeByte(0xCA);
        buffer.writeByte(0xFE);
        buffer.writeBytes(new byte[]{0x00, 0x00, 0x0c});
        buffer.writeBytes("HELLO, WORLD".getBytes());
        channel.writeInbound(buffer);
    }

    public static void testoffset2() {
        EmbeddedChannel channel = new EmbeddedChannel(
                new LengthFieldBasedFrameDecoder(1024, 0, 3, 2, 0),
                new LoggingHandler(LogLevel.DEBUG),
                new MyHanlder()
        );

        ByteBuf buffer = ByteBufAllocator.DEFAULT.buffer();
        buffer.writeBytes(new byte[]{0x00, 0x00, 0x0c});
        buffer.writeByte(0xCA);
        buffer.writeByte(0xFE);
        buffer.writeBytes("HELLO, WORLD".getBytes());
        channel.writeInbound(buffer);

    }

    public static void testoffset3() {
        EmbeddedChannel channel = new EmbeddedChannel(
                new LengthFieldBasedFrameDecoder(1024, 1, 2, 1, 0),
                new LoggingHandler(LogLevel.DEBUG),
                new MyHanlder()
        );

        ByteBuf buffer = ByteBufAllocator.DEFAULT.buffer();
        buffer.writeByte(0xCA);
        buffer.writeBytes(new byte[]{0x00, 0x0c});
        buffer.writeByte(0xFE);
        buffer.writeBytes("HELLO, WORLD".getBytes());
        channel.writeInbound(buffer);

    }

    private static void send(ByteBuf buf, String content) {
        byte[] bytes = content.getBytes();
        int length = bytes.length;
        buf.writeInt(length);
        buf.writeBytes(bytes);
    }


}