package com.anbei.pile.model.realtime;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/4 17:10
 */
@Data
public class HandshakeData {
    private String transactionId;
    private String pileCode;
    private int gunNo;
    private String bmsProtocolVersion;     // V1.1
    private BatteryType batteryType;
    private double ratedCapacity;          // Ah
    private double ratedVoltage;           // V
    private String manufacturer;           // ASCII
    private String batterySerial;          // Hex
    private int manufactureYear;
    private int manufactureMonth;
    private int manufactureDay;
    private int chargeCycles;
    private String ownership;              // 自有/租赁
    private String vin;                    // 17位
    private String softwareVersion;        // 2025-11-15 V1.16
    private LocalDateTime reportTime = LocalDateTime.now();


    // 电池类型枚举
    public enum BatteryType {
        LEAD_ACID(0x01, "铅酸电池"),
        NICKEL_HYDROGEN(0x02, "氢电池"),
        LFP(0x03, "磷酸铁锂电池"),
        LMO(0x04, "锰酸锂电池"),
        LCO(0x05, "钴酸锂电池"),
        TERNARY(0x06, "三元材料电池"),
        POLYMER(0x07, "聚合物锂离子电池"),
        LTO(0x08, "钛酸锂电池"),
        OTHER(0xFF, "其他");

        private final int code;
        private final String desc;
        BatteryType(int code, String desc) { this.code = code; this.desc = desc; }
        public static BatteryType of(int code) {
            for (BatteryType t : values()) if (t.code == code) return t;
            return OTHER;
        }
        public String getDesc() { return desc; }
    }
}