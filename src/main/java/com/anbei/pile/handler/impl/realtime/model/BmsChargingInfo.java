package com.anbei.pile.handler.impl.realtime.model;

import lombok.Data;
import lombok.Getter;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/11 15:56
 */
@Data
public class BmsChargingInfo {
    private String transactionId;
    private String pileCode;
    private Integer gunNo;

    // 温度电压
    private Integer maxVoltageCellId;     // 1~256
    private Integer maxBatteryTemp;       // ℃，-50偏移
    private Integer maxTempProbeId;       // 1~128
    private Integer minBatteryTemp;       // ℃，-50偏移
    private Integer minTempProbeId;       // 1~128

    // 状态位图
    private Status voltageStatus;         // 过高/过低
    private Status socStatus;
    private Status currentStatus;
    private Status batteryTempStatus;
    private Status insulationStatus;
    private Status connectorStatus;
    private Boolean chargingAllowed;      // 允许充电
    public boolean isChargingAllowed() {
        return Boolean.TRUE.equals(chargingAllowed);
    }
    @Getter
    public enum Status {
        NORMAL(0, "正常"),
        HIGH(1, "过高/过流"),
        LOW(2, "过低/不可信"),
        UNKNOWN(-1, "未知");

        private final int code;
        private final String desc;

        Status(int code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public static Status of(int code) {
            switch (code) {
                case 0:
                    return NORMAL;
                case 1:
                    return HIGH;
                case 2:
                    return LOW;
                default:
                    return UNKNOWN;
            }
        }
    }
}