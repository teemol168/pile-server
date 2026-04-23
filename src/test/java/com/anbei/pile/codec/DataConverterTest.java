package com.anbei.pile.codec;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/4 8:39
 */
class DataConverterTest {
    private DataConverter converter;

    /**
     * 字节数组转十六进制字符串（用于调试）
     */
    public String bytesToHex(byte[] bytes) {
        if (bytes == null) return "";
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }

    @BeforeEach
    public void setUp() {
        converter = new DataConverter();
    }

    @Test
    public void testBytes2Hex() {
        byte[] bytes = {(byte) 0x01, 0x02, (byte)0xA0,(byte) 0x86};
        String hex = bytesToHex(bytes);
        System.out.println("Bytes转Hex：" + hex);
    }
    // -----------------------------
    // 1️⃣ BCD 编解码
    // -----------------------------
    @Test
    public void testBcdConversion() {
        String pileCode = "55031412782305";
        byte[] bcd = converter.fromBcd(pileCode, 7);

        System.out.println("BCD编码结果：" + Arrays.toString(bcd)+" Hex="+bytesToHex(bcd));

        String decoded = converter.toBcd(bcd, 0, 7);
        System.out.println("BCD解码结果：" + decoded);

        assertEquals(pileCode, decoded, "BCD编码解码不一致！");
    }
    @Test
    public void testShortBcdConversion() {
        String pileCode = "5503141278";
        byte[] bcd = converter.fromBcd(pileCode, 7);

        System.out.println("BCD编码结果：" + Arrays.toString(bcd));

        String decoded = converter.toBcd(bcd, 0, 7);
        System.out.println("BCD解码结果：" + decoded);

        assertEquals("0000"+pileCode, decoded, "BCD编码解码不一致！");
    }
    // -----------------------------
    // 3️⃣ BIN 转换（小端）账户余额
    // -----------------------------
    @Test
    public void testBinLittleEndian() {
        double scale = 0.01;
        double balance = 1000.00; // 单位：元
        byte[] bytes = converter.fromBin(balance, 4, scale);
        System.out.println("BIN小端编码：" + Arrays.toString(bytes)+" Hex="+bytesToHex(bytes));

        double decoded = converter.toBin(bytes, 0, 4, scale);
        System.out.println("BIN小端解码余额：" + decoded);

        assertEquals(balance, decoded, 0.001, "BIN小端余额转换不一致！");
    }

    @Test
    public void testBinBigDecimal() {
        DataConverter converter = new DataConverter();

        // 1. 1000.00 → BIN
        BigDecimal balance = new BigDecimal("1000.00");
        byte[] bytes = converter.fromBinBigDecimal(balance, 4, 0.01);
        System.out.println("Hex: " + bytesToHex(bytes)); // A0860100
        assertEquals("A0860100", bytesToHex(bytes), "BIN小端余额转换不一致！");

        // 2. BIN → BigDecimal
        byte[] data = {(byte)0xA0, (byte)0x86, 0x01, 0x00};
        BigDecimal result = converter.toBinBigDecimal(data, 0, 4, 0.01);
        System.out.println("Result: " + result); // 1000.00
    }

    @Test
    public void testfromBinHex() {
        byte[] bytes = converter.fromBinHex("ABC", 8);       // → 0000000000000ABC
        System.out.println("Hex: " + bytesToHex(bytes));

        bytes =converter.fromBinHex("D14B0A54", 8);  // → D14B0A54 + 高位0 → 00000000D14B0A54
        System.out.println("Hex: " + bytesToHex(bytes));
    }
    // -----------------------------
    // 4️⃣ CP56Time2a 时间格式
    // -----------------------------
    @Test
    public void testCp56Time2a() {
        String time = "2020-03-16 17:14:47";

        byte[] bytes = converter.fromCp56Time2a(time);
        System.out.println("CP56Time2a编码：" +bytesToHex(bytes));

        String decoded = converter.toCp56Time2aString(bytes, 0);
        System.out.println("CP56Time2a解码：" + decoded);

        assertEquals(time, decoded, "CP56Time2a编码/解码不匹配！");

        time="2020-03-16 17:14:47";
        assertEquals("98B70E11100314",bytesToHex(converter.fromCp56Time2a(time)));

        bytes = converter.fromBinHex("98B70E11100314",7);
        decoded = converter.toCp56Time2aString(bytes, 0);
        assertEquals("2020-03-16 17:14:47", decoded,"解析后的时间不一致");
    }

    // -----------------------------
    // 5️⃣ ASCII 转换
    // -----------------------------
    @Test
    public void testAscii() {
        String version = "V1.5.3";
        byte[] bytes = converter.fromAscii(version, 8);
        System.out.println("ASCII编码：" + Arrays.toString(bytes));

        String decoded = converter.toAscii(bytes, 0, 8);
        System.out.println("ASCII解码：" + decoded);

        assertEquals(version, decoded.trim(), "ASCII转换不一致！");
    }
}