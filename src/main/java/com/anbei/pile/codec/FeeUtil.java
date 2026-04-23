package com.anbei.pile.codec;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/6 15:46
 */
public class FeeUtil
{
    // 常量定义：时段类型映射（与协议0x0A命令体时段类型枚举对应）
    public static final byte TYPE_PEAK = 0x00;    // 尖
    public static final byte TYPE_RUSH = 0x01;    // 峰
    public static final byte TYPE_FLAT = 0x02;    // 平
    public static final byte TYPE_VALLEY = 0x03;  // 谷
    // 常量定义：单价放大倍数（协议要求5位小数，放大100000倍转为整数）
    public static final int PRICE_SCALE = 100000;

    public static void writeLittleEndian(byte[] buf, int offset, int value) {
        buf[offset]     = (byte) (value & 0xFF);
        buf[offset + 1] = (byte) ((value >> 8) & 0xFF);
        buf[offset + 2] = (byte) ((value >> 16) & 0xFF);
        buf[offset + 3] = (byte) ((value >> 24) & 0xFF);
    }

    public static boolean isTimeInPeriodInclusive(String current, String start, String end) {
        if (start == null || end == null) return false;
        int curr = timeToMinutes(current);
        int s = timeToMinutes(start);
        int e = timeToMinutes(end);

        if (s <= e) {
            // 不跨天：包含 end
            return curr >= s && curr < e;
        } else {
            // 跨天：如 22:00 - 06:00
            return curr >= s || curr < e;
        }
    }

    public static int timeToMinutes(String time) {
        String[] parts = time.split(":");
        int h = Integer.parseInt(parts[0]);
        int m = Integer.parseInt(parts[1]);
        return h * 60 + m;
    }
    /**
     * 辅助方法：将时段类型字符串（尖/峰/平/谷）转为协议定义的BIN码
     */
    public static byte getTypeCode(String type) {
        switch (type) {
            case "尖":
                return TYPE_PEAK;
            case "峰":
                return TYPE_RUSH;
            case "平":
                return TYPE_FLAT;
            case "谷":
                return TYPE_VALLEY;
            default:
                throw new RuntimeException("不支持的时段类型：" + type);
        }
    }
}
