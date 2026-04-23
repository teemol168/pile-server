package com.anbei.pile.codec;

import com.anbei.pile.constant.FrameType;
import com.anbei.pile.model.Frame;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/10/27 11:14
 */
class FrameCodecTest {
    private final FrameCodec codec = new FrameCodec();

    @Test
    void testDecodeValidHeartbeatLittleEndian() {
        ByteBuf buf = Unpooled.wrappedBuffer(new byte[]{
                (byte) 0x68, (byte) 0x0D, (byte) 0x00, (byte) 0x01,
                (byte) 0x00, (byte) 0x03, (byte) 0x32, (byte) 0x01,
                (byte) 0x02, (byte) 0x00, (byte) 0x00, (byte) 0x00,
                (byte) 0x01, (byte) 0x01, (byte) 0x00, (byte) 0xF1, (byte) 0x1A
        });
        Frame frame = codec.decode(buf);
        assertNotNull(frame);
        assertEquals(FrameType.HEARTBEAT_REQUEST, frame.getFrameType());
        assertEquals(256, frame.getSequence());
        assertEquals(9, frame.getBody().length);
        assertEquals(0xF11A, frame.getCrc() & 0xFFFF);
    }

    @Test
    void testDecodeValidHeartbeatBigEndian() {
        ByteBuf buf = Unpooled.wrappedBuffer(new byte[]{
                0x68, 0x0D, 0x00, 0x01, 0x00, 0x03, 0x32, 0x01, 0x02, 0x00, 0x00, 0x00, 0x01, 0x01, 0x00, (byte) 0x1A, (byte) 0xF1
        });
        Frame frame = codec.decode(buf);
        assertNotNull(frame);
        assertEquals(FrameType.HEARTBEAT_REQUEST, frame.getFrameType());
    }

    public int calculateCrcFromHex(String hexStr, int start, int end) {
        // 步骤1：去除空格，并按每2位插入空格
        String noSpaces = hexStr.trim().replaceAll("\\s+", "");
        if (noSpaces.length() % 2 != 0) {
            throw new IllegalArgumentException("十六进制字符串长度必须为偶数！");
        }

        StringBuilder spaced = new StringBuilder();
        for (int i = 0; i < noSpaces.length(); i += 2) {
            if (i > 0) spaced.append(" ");
            spaced.append(noSpaces, i, i + 2);
        }
        String hexWithSpaces = spaced.toString();
        System.out.println("格式化后: " + hexWithSpaces);

        // 步骤2：转为 byte[]
        byte[] data = hexToBytes(hexWithSpaces);

        // 步骤3：计算 CRC（从索引2开始，到倒数第2字节结束）
        if (data.length < 4) {
            throw new IllegalArgumentException("数据长度太短，无法计算 CRC");
        }
        return codec.calculateProtocolCRC(data, start, end);
    }

    /**
     * 将带空格的十六进制字符串转为 byte[]
     */
    private byte[] hexToBytes(String hex) {
        String[] parts = hex.trim().split("\\s+");
        byte[] bytes = new byte[parts.length];
        for (int i = 0; i < parts.length; i++) {
            bytes[i] = (byte) Integer.parseInt(parts[i], 16);
        }
        return bytes;
    }

    @Test
    void testCalculateCrc() {
        String strHex = "68 0D 00 01 00 05 32 05 02 00 00 00 01 00 00 68 90";
        int crc = calculateCrcFromHex(strHex, 2, strHex.replaceAll("\\s", "").length() / 2 - 2);
        System.out.println("计算得到的 CRC: 0x" + String.format("%04X", crc));

        strHex = "68 0D 00 01 00 05 32 05 02 00 00 00 01 00 02 68 90";
        crc = calculateCrcFromHex(strHex, 2, strHex.replaceAll("\\s", "").length() / 2 - 2);
        System.out.println("计算得到的 CRC: 0x" + String.format("%04X", crc));
    }
}