package com.anbei.pile.utils;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author shuzhong
 * @Description 交易流水号工具类（静态工具类）
 * 协议规范：桩号(7bytes) + 枪号(1byte) + 年月日时分秒(6bytes) + 自增序号(2bytes)
 * @createTime 2025/11/3 17:13
 **/
public final class TransactionIdUtil {

    // 私有构造函数，防止实例化
    private TransactionIdUtil() {
        throw new UnsupportedOperationException("工具类不能实例化");
    }

    // 序列号计数器（线程安全）
    private static final AtomicInteger SEQUENCE_COUNTER = new AtomicInteger(0);

    /**
     * 生成交易流水号
     *
     * @param pileCode 桩编号（7字节BCD）
     * @param gunNo    枪号（1字节BCD）
     * @param time     时间（用于年月日时分秒部分）
     * @return 32字符的交易流水号
     */
    public static String generate(String pileCode, int gunNo, LocalDateTime time) {
        // 桩号：7字节BCD（14字符）
        String pilePart = formatPileCode(pileCode);

        // 枪号：1字节BCD（2字符）
        String gunPart = String.format("%02d", gunNo);

        // 时间：6字节BCD（12字符，YYMMDDHHMMSS格式）
        String timePart = formatTime(time);

        // 自增序号：2字节BCD（4字符，范围0000-FFFF）
        String seqPart = formatSequence();

        return pilePart + gunPart + timePart + seqPart;
    }

    /**
     * 生成交易流水号（使用当前时间）
     */
    public static String generate(String pileCode, int gunNo) {
        return generate(pileCode, gunNo, LocalDateTime.now());
    }

    /**
     * 格式化桩号（7字节BCD，不足14字符补0）
     */
    private static String formatPileCode(String pileCode) {
        if (pileCode == null) {
            throw new IllegalArgumentException("桩号不能为空");
        }

        // 移除非数字字符
        String cleanCode = pileCode.replaceAll("[^0-9]", "");

        if (cleanCode.length() > 14) {
            throw new IllegalArgumentException("桩号长度超过14位: " + pileCode);
        }

        // 左补零到14位
        return String.format("%14s", cleanCode).replace(' ', '0');
    }

    /**
     * 格式化时间（6字节BCD，YYMMDDHHMMSS格式）
     */
    private static String formatTime(LocalDateTime time) {
        if (time == null) {
            time = LocalDateTime.now();
        }

        // YYMMDDHHMMSS格式（12字符）
        return String.format("%02d%02d%02d%02d%02d%02d",
                time.getYear() % 100, // 取后两位年份
                time.getMonthValue(),
                time.getDayOfMonth(),
                time.getHour(),
                time.getMinute(),
                time.getSecond());
    }

    /**
     * 格式化自增序号（2字节BCD，4字符）
     */
    private static String formatSequence() {
        int sequence = SEQUENCE_COUNTER.incrementAndGet() & 0xFFFF; // 限制在0-65535范围内
        return String.format("%04X", sequence);
    }

    /**
     * 解析交易流水号
     */
    public static TransactionId parse(String transactionId) {
        if (transactionId == null || transactionId.length() != 32) {
            throw new IllegalArgumentException("交易流水号长度必须为32字符");
        }

        TransactionId result = new TransactionId();

        // 桩号：前14字符（7字节BCD）
        result.setPileCode(transactionId.substring(0, 14).replaceAll("^0+", ""));

        // 枪号：第15-16字符（1字节BCD）
        result.setGunNo(Integer.parseInt(transactionId.substring(14, 16), 16));

        // 时间：第17-28字符（6字节BCD，YYMMDDHHMMSS格式）
        String timeStr = transactionId.substring(16, 28);
        result.setTime(parseTime(timeStr));

        // 自增序号：第29-32字符（2字节BCD）
        result.setSequence(Integer.parseInt(transactionId.substring(28, 32), 16));

        return result;
    }

    /**
     * 解析时间字符串（YYMMDDHHMMSS → LocalDateTime）
     */
    private static LocalDateTime parseTime(String timeStr) {
        if (timeStr.length() != 12) {
            throw new IllegalArgumentException("时间格式必须为12位数字");
        }

        int year = Integer.parseInt(timeStr.substring(0, 2)) + 2000; // YY → YYYY
        int month = Integer.parseInt(timeStr.substring(2, 4));
        int day = Integer.parseInt(timeStr.substring(4, 6));
        int hour = Integer.parseInt(timeStr.substring(6, 8));
        int minute = Integer.parseInt(timeStr.substring(8, 10));
        int second = Integer.parseInt(timeStr.substring(10, 12));

        return LocalDateTime.of(year, month, day, hour, minute, second);
    }

    /**
     * 验证交易流水号格式
     */
    public static boolean isValid(String transactionId) {
        if (transactionId == null || transactionId.length() != 32) {
            return false;
        }

        try {
            parse(transactionId);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 重置序列号（用于测试）
     */
    public static void resetSequence() {
        SEQUENCE_COUNTER.set(0);
    }

    /**
     * 获取当前序列号值（用于调试）
     */
    public static int getCurrentSequence() {
        return SEQUENCE_COUNTER.get();
    }

    /**
     * 交易流水号解析结果（静态内部类）
     */
    public static class TransactionId {
        private String pileCode;
        private int gunNo;
        private LocalDateTime time;
        private int sequence;

        // getter/setter方法
        public String getPileCode() {
            return pileCode;
        }

        public void setPileCode(String pileCode) {
            this.pileCode = pileCode;
        }

        public int getGunNo() {
            return gunNo;
        }

        public void setGunNo(int gunNo) {
            this.gunNo = gunNo;
        }

        public LocalDateTime getTime() {
            return time;
        }

        public void setTime(LocalDateTime time) {
            this.time = time;
        }

        public int getSequence() {
            return sequence;
        }

        public void setSequence(int sequence) {
            this.sequence = sequence;
        }

        @Override
        public String toString() {
            return "TransactionId{" +
                    "pileCode='" + pileCode + '\'' +
                    ", gunNo=" + gunNo +
                    ", time=" + time +
                    ", sequence=" + sequence +
                    '}';
        }
    }
}