package com.anbei.pile.model.fee;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/8 21:30
 */
@DisplayName("StopReason 停止原因枚举测试")
class FeeEnumTest {
    @ParameterizedTest(name = "{0} → {1}")
    @CsvSource({
            "0x40, 结束充电，APP远程停止",
            "0x41, 结束充电，SOC达到100%",
            "0x42, 结束充电，充电电量满足设定条件",
            "0x45, 结束充电，手动停止充电",
            "0x4A, 充电启动失败，充电桩控制系统故障",
            "0x4E, 充电启动失败，余额不足",
            "0x50, 充电启动失败，急停开入",
            "0x6A, 充电异常中止，系统闭锁",
            "0x6B, 充电异常中止，导引断开",
            "0x72, 充电异常中止，急停开入",
            "0x7C, 充电异常中止，电池组过温",
            "0x83, 充电异常中止，充电桩断电",
            "0x90, 未知原因停止"
    })
    @DisplayName("常见停止原因测试")
    void testCommonStopReasons(int code, String expectedDesc) {
        FeeEnum.StopReason reason = FeeEnum.StopReason.of(code);
        assertNotNull(reason);
        assertEquals(expectedDesc, reason.getDesc());
        assertEquals(code, reason.getCode());
    }

    @Test
    @DisplayName("所有 162 个枚举都能被正确查找")
    void testAllEnumValues() {
        for (FeeEnum.StopReason expected : FeeEnum.StopReason.values()) {
            FeeEnum.StopReason actual = FeeEnum.StopReason.of(expected.getCode());
            assertEquals(expected, actual,
                    String.format("代码 0x%02X 查找失败", expected.getCode()));
        }
    }

    @Test
    @DisplayName("真实账单场景模拟")
    void testRealBillScenario() {
        // 模拟一笔 APP 远程停止的账单
        byte stopCode = 0x40;
        FeeEnum.StopReason reason = FeeEnum.StopReason.of(stopCode & 0xFF);

        String log = String.format("账单结束，交易号=320102..., 停止原因=%s (0x%02X)",
                reason.getDesc(), stopCode);

        assertEquals("账单结束，交易号=320102..., 停止原因=结束充电，APP远程停止 (0x40)", log);
        System.out.println(log);
    }
}