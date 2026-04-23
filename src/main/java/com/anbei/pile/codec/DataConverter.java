package com.anbei.pile.codec;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @author shuzhong
 * @Description 数据格式转换
 * @createTime 2025/10/21 21:08
 */
@Slf4j
@Component
public class DataConverter {
    /**
     * BCD码转字符串（每个字节拆分为高4位和低4位的十进制数字）
     * 示例：
     *  data = {0x12, 0x34, 0x56, 0x78}
     *  输出 = "12345678"
     */
    public String toBcd(byte[] data, int offset, int length) {
        if (data == null || offset < 0 || offset + length > data.length || length < 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder(length * 2);
        for (int i = offset; i < offset + length; i++) {
            int b = data[i] & 0xFF;
            int hi = b >> 4;
            int lo = b & 0x0F;
            if (hi > 9 || lo > 9) {
                log.warn("Invalid BCD byte at offset {}: 0x{}", offset + i, Integer.toHexString(b));
                // 或者抛异常：throw new IllegalArgumentException(...)
            }
            sb.append(hi).append(lo);
        }
        String result = sb.toString();
        return result.isEmpty() ? "0" : result.replaceFirst("^0+(?!$)", "");
    }

    public byte[] fromBcd(String bcd, int length) {
        bcd = bcd == null ? "" : bcd;
        // 1. 清理输入：去空格、非数字
        String clean = bcd.replaceAll("\\D", "");

        // 2. 长度校验
        if (clean.length() > length * 2) {
            throw new IllegalArgumentException("BCD too long: " + bcd + ", max " + (length * 2) + " digits");
        }
        if (clean.isEmpty()) clean = "0";

        // 3. 左补 0 到固定长度（字符串层面）
        String padded = String.format("%" + (length * 2) + "s", clean).replace(' ', '0');

        // 4. 每2字符 → 1字节（BCD 编码）
        byte[] bytes = new byte[length];
        for (int i = 0; i < length; i++) {
            String pair = padded.substring(i * 2, i * 2 + 2);
            int hi = Character.digit(pair.charAt(0), 10);
            int lo = Character.digit(pair.charAt(1), 10);
            bytes[i] = (byte) ((hi << 4) | lo);
        }
        return bytes;
    }

    public double toBin(byte[] data, int offset, int length, double scale) {
        long value = 0;
        for (int i = 0; i < length; i++) {
            value |= ((long) (data[offset + i] & 0xFF)) << (8 * i);  // 小端：i 从 0 开始
        }
        return value * scale;
    }

    public byte[] fromBin(double value, int length, double scale) {
        long intValue = (long) (value / scale);
        byte[] bytes = new byte[length];
        for (int i = 0; i < length; i++) {
            bytes[i] = (byte) ((intValue >> (8 * i)) & 0xFF);  // 小端：低位放低地址
        }
        return bytes;
    }

    /**
     * 专门处理整数的方法
     */
    public int toBinInt(byte[] data, int offset, int length, double scale) {
        double result = toBin(data, offset, length, scale);
        return safeDoubleToInt(result);
    }

    /**
     * 安全地将double转换为int
     */
    private int safeDoubleToInt(double value) {
        if (value > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("值超出Integer范围: " + value);
        }
        if (value < Integer.MIN_VALUE) {
            throw new IllegalArgumentException("值小于Integer最小值: " + value);
        }
        return (int) Math.round(value); // 或者使用 (int) value 直接截断
    }

    // ==================== BIN 补零（十六进制字符串） ====================

    /**
     * 十六进制字符串 → BIN 字节数组（自动高位补0）
     */
    public byte[] fromBinHex(String hex, int byteLength) {
        hex = hex == null ? "" : hex;
        String clean = hex.replaceAll("\\s", "").toUpperCase();
        if (clean.length() > byteLength * 2) {
            throw new IllegalArgumentException("Hex too long: " + hex);
        }

        // 1. 左补 0 到固定长度（字符串层面）
        String padded = String.format("%" + (byteLength * 2) + "s", clean).replace(' ', '0');

        // 2. 每2字符转1字节（小端序）
        byte[] bytes = new byte[byteLength];
        for (int i = 0; i < byteLength; i++) {
            String h = padded.substring(i * 2, i * 2 + 2);
            bytes[i] = (byte) Integer.parseInt(h, 16);
        }
        return bytes;
    }

    // ==================== BIN → BigDecimal ====================

    /**
     * BIN 小端字节 → BigDecimal
     * @param data   字节数组
     * @param offset 偏移
     * @param length 字节数
     * @param scale  放大倍率（如 0.01 表示 ×100）
     * @return BigDecimal
     */
    public BigDecimal toBinBigDecimal(byte[] data, int offset, int length, double scale) {
        long value = 0;
        for (int i = 0; i < length; i++) {
            value |= ((long) (data[offset + i] & 0xFF)) << (8 * i);
        }
        return BigDecimal.valueOf(value).multiply(BigDecimal.valueOf(scale));
    }

    // ==================== BigDecimal → BIN ====================

    /**
     * BigDecimal → BIN 小端字节
     * @param value  原始值（如 1000.00）
     * @param length 字节数
     * @param scale  放大倍率（如 0.01）
     * @return byte[]
     */
    public byte[] fromBinBigDecimal(BigDecimal value, int length, double scale) {
        // value / scale → 整数
        BigDecimal scaled = value.divide(BigDecimal.valueOf(scale), 0, RoundingMode.HALF_UP);
        long intValue = scaled.longValue();

        byte[] bytes = new byte[length];
        for (int i = 0; i < length; i++) {
            bytes[i] = (byte) ((intValue >> (8 * i)) & 0xFF);
        }
        return bytes;
    }

    // 重载：整数输入
    public byte[] fromBinBigDecimal(long value, int length) {
        return fromBinBigDecimal(BigDecimal.valueOf(value), length, 1.0);
    }

    public String toAscii(byte[] data, int offset, int length) {
        return new String(data, offset, length).trim();
    }

    public byte[] fromAscii(String ascii, int length) {
        byte[] bytes = new byte[length];
        byte[] src = ascii.getBytes();
        System.arraycopy(src, 0, bytes, 0, Math.min(src.length, length));
        return bytes;
    }

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 将 7 字节 CP56Time2a 转换为 LocalDateTime
     */
    public LocalDateTime toCp56Time2a(byte[] data, int offset) {
        int millis = ((data[offset] & 0xFF) | ((data[offset + 1] & 0xFF) << 8));
        if (millis > 59999) millis = 59999; // 防止异常

        int minute = data[offset + 2] & 0x3F;   // 分钟 0-59
        int hour = data[offset + 3] & 0x1F;     // 小时 0-23
        int dayOfMonth = data[offset + 4] & 0x1F; // 日期 1-31
        int dayOfWeek = (data[offset + 4] >> 5) & 0x07; // 星期几（可选）
        int month = data[offset + 5] & 0x0F;    // 月份 1-12
        int year = data[offset + 6] & 0x7F;     // 年份后两位
        int fullYear = 2000 + year;

        int second = millis / 1000;
        int milli = millis % 1000;

        return LocalDateTime.of(fullYear, month, dayOfMonth, hour, minute, second, milli * 1_000_000);
    }

    /**
     * 将 7 字节 CP56Time2a 转换为 yyyy-MM-dd HH:mm:ss 字符串
     */
    public String toCp56Time2aString(byte[] data, int offset) {
        LocalDateTime dt = toCp56Time2a(data, offset);
        return dt.format(TIME_FORMATTER);
    }

    /**
     * 将 yyyy-MM-dd HH:mm:ss 转换为 7 字节 CP56Time2a
     */
    public byte[] fromCp56Time2a(String time) {
        LocalDateTime dt = LocalDateTime.parse(time, TIME_FORMATTER);
        return fromCp56Time2a(dt);
    }

    /**
     * 将 LocalDateTime 转换为 7 字节 CP56Time2a
     */
    public byte[] fromCp56Time2a(LocalDateTime dt) {
        byte[] bytes = new byte[7];

        int millis = dt.getSecond() * 1000 + dt.getNano() / 1_000_000;
        bytes[0] = (byte) (millis & 0xFF);
        bytes[1] = (byte) ((millis >> 8) & 0xFF);
        bytes[2] = (byte) (dt.getMinute() & 0x3F);
        bytes[3] = (byte) (dt.getHour() & 0x1F);

        //示例包没有严格按协议，只取了日期，星期没有算
//        int dayOfMonth = dt.getDayOfMonth() & 0x1F;
//        int dayOfWeek = dt.getDayOfWeek().getValue() & 0x07; // Monday=1...Sunday=7
//        bytes[4] = (byte) ((dayOfWeek << 5) | dayOfMonth);
        int dayOfMonth = dt.getDayOfMonth() & 0x1F;
        bytes[4] = (byte) (dayOfMonth & 0x1F); // (dayOfWeek<<5) | dayOfMonth ; dayOfWeek=0

        bytes[5] = (byte) (dt.getMonthValue() & 0x0F);
        bytes[6] = (byte) ((dt.getYear() - 2000) & 0x7F);

        return bytes;
    }

    public String bytesToHex(byte[] data, int offset, int length) {
        StringBuilder sb = new StringBuilder(length * 2);
        for (int i = offset; i < offset + length; i++) {
            sb.append(String.format("%02X", data[i]));
        }
        return sb.toString();
    }

}