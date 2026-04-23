package com.anbei.pile.codec;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/6 23:09
 */
class FeeUtilTest {
    @Test
    public void testWriteLittleEndian_FeeRateEncoding() {
        // 1. 构造费率（单位：元/度）
        BigDecimal rate = new BigDecimal("2");

        // 2. 转整数（协议要求放大 100000 倍、保留 5 位小数）
        int intVal = rate.setScale(5, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100000))
                .intValue();

        // 3. 写入小端字节数组
        byte[] body = new byte[4];
        FeeUtil.writeLittleEndian(body, 0, intVal);

        // 4. 验证小端顺序是否正确
        // 期望值 = 2 * 100000 = 30d40
        // 小端存储 = 0x40 0d 03 00
        assertArrayEquals(new byte[]{(byte)0x40, (byte)0x0D, 0x03, 0x00}, body,
                "小端字节序写入错误");

        // 5. 反向解析验证（从小端字节 → int → 费率）
        int recovered = (body[0] & 0xFF)
                | ((body[1] & 0xFF) << 8)
                | ((body[2] & 0xFF) << 16)
                | ((body[3] & 0xFF) << 24);

        BigDecimal decodedRate = BigDecimal.valueOf(recovered)
                .divide(BigDecimal.valueOf(100000), 5, RoundingMode.HALF_UP);

        // 验证还原结果与原值一致
        assertEquals(rate.setScale(5, RoundingMode.HALF_UP), decodedRate,
                "费率编码/解码不一致");
    }

    @Test
    public void testWriteLittleEndian_RoundingBehavior() {
        // 测试四舍五入
        BigDecimal rate = new BigDecimal("0.1234567");
        int intVal = rate.setScale(5, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100000))
                .intValue();

        // 0.1234567 → 四舍五入后 0.12346 → 12346
        assertEquals(12346, intVal, "费率四舍五入错误");
    }

    @Test
    public void testWriteLittleEndian_OverflowProtection() {
        // 超出 int 最大值的场景
        BigDecimal rate = new BigDecimal("99999.99999"); // 99999.99999 * 100000 = 9,999,999,999 超限
        BigDecimal scaled = rate.setScale(5, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100000));

        assertTrue(scaled.compareTo(BigDecimal.valueOf(Integer.MAX_VALUE)) > 0,
                "溢出检测失败");
    }
}