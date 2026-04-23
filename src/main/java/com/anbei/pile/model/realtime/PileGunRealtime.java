package com.anbei.pile.model.realtime;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/4 16:30
 */
@Data
public class PileGunRealtime {
    private String pileCode;
    private Integer gunNo;

    private Integer status;
    private Integer gunReturned;     // 0=否 1=是 2=未知
    private Integer gunConnected;
    private Double voltage;
    private Double current;
    private Integer gunTemp;
    private String gunCode;
    private Integer soc;
    private Integer batteryMaxTemp;
    private Integer chargedMinutes;
    private Integer remainMinutes;
    private double energy;
    private double lossEnergy;
    private BigDecimal chargedAmount;
    private Integer faultBits;
    private String faultDesc;

    private String transactionId;
    private String lastTransactionId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime = LocalDateTime.now();


    // 状态枚举
    public enum GunStatus {
        OFFLINE(0x00, "离线"),
        FAULT(0x01, "故障"),
        IDLE(0x02, "空闲"),
        CHARGING(0x03, "充电");

        private final int code;
        private final String desc;

        GunStatus(int code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public static GunStatus of(int code) {
            for (GunStatus s : values()) if (s.code == code) return s;
            return IDLE;
        }

        public String getDesc() {
            return desc;
        }
    }

    public enum GunReturnStatus {
        NO(0x00, "未归位"), YES(0x01, "已归位"), UNKNOWN(0x02, "未知");
        private final int code;
        private final String desc;

        GunReturnStatus(int code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public static GunReturnStatus of(int code) {
            for (GunReturnStatus s : values()) if (s.code == code) return s;
            return UNKNOWN;
        }
    }

    public enum HardwareFault {
        EMERGENCY(1, "急停按钮动作"),
        NO_MODULE(2, "无可用整流模块"),
        OVER_TEMP(3, "出风口温度过高"),
        AC_SURGE(4, "交流防雷故障"),
        DC20_COMM(5, "DC20通信中断"),
        INSULATION(6, "绝缘检测中断"),
        METER_COMM(7, "电表通信中断"),
        CARD_READER(8, "读卡器通信中断"),
        RC10_COMM(9, "RC10通信中断"),
        FAN(10, "风扇调速板故障"),
        DC_FUSE(11, "直流熔断器故障"),
        CONTACTOR(12, "高压接触器故障"),
        DOOR_OPEN(13, "门打开");

        private final int bit;
        private final String desc;

        HardwareFault(int bit, String desc) {
            this.bit = bit;
            this.desc = desc;
        }

        public int getBit() {
            return bit;
        }

        public String getDesc() {
            return desc;
        }
    }
}