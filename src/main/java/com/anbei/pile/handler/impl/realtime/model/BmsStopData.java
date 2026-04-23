package com.anbei.pile.handler.impl.realtime.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/8 14:25
 */
@Data
public class BmsStopData {
    private String transactionId;
    private String pileCode;
    private int gunNo;

    private List<String> stopReasons = new ArrayList<>();
    private List<String> faultReasons = new ArrayList<>();
    private List<String> errorReasons = new ArrayList<>();

    public void addStopReason(String r) { stopReasons.add(r); }
    public void addFaultReason(String r) { faultReasons.add(r); }
    public void addErrorReason(String r) { errorReasons.add(r); }

    public String getAllReasons() {
        return String.format("BMS中止[%s] 故障[%s] 错误[%s]",
                String.join(",", stopReasons),
                String.join(",", faultReasons),
                String.join(",", errorReasons));
    }

    // 4. BMS 中止充电原因（1字节）
    public enum BmsStopReason {
        SOC_TARGET(0b00000011, "所需求的SOC目标值"),
        VOLTAGE_TARGET(0b00001100, "达到总电压的设定值"),
        CELL_VOLTAGE_TARGET(0b00110000, "达到单体电压设定值"),
        CHARGER_STOP(0b11000000, "充电机主动中止");

        private final int mask;
        private final String desc;
        BmsStopReason(int mask, String desc) { this.mask = mask; this.desc = desc; }
        public int getMask() { return mask; }
        public String getDesc() { return desc; }
    }

    // 5. BMS 中止充电故障原因（2字节）
    public enum BmsFaultReason {
        INSULATION(0b0000000000000011, "绝缘故障"),
        CONNECTOR_OVER_TEMP(0b0000000000001100, "输出连接器过温故障"),
        BMS_COMPONENT_OVER_TEMP(0b0000000000110000, "BMS元件、输出连接器过温"),
        CONNECTOR_FAULT(0b0000000011000000, "充电连接器故障"),
        BATTERY_OVER_TEMP(0b0000110000000000, "电池组温度过高故障"),
        RELAY_FAULT(0b0011000000000000, "高压继电器故障"),
        VOLTAGE_DETECT_2(0b1100000000000000, "检测点2电压检测故障"),
        OTHER_FAULT(0b0000001100000000, "其他故障"); // 15-16位

        private final int mask;
        private final String desc;
        BmsFaultReason(int mask, String desc) { this.mask = mask; this.desc = desc; }
        public int getMask() { return mask; }
        public String getDesc() { return desc; }
    }

    // 6. BMS 中止充电错误原因（1字节）
    public enum BmsErrorReason {
        CURRENT_OVER(0b00000011, "电流过大"),
        VOLTAGE_ABNORMAL(0b00001100, "电压异常");

        private final int mask;
        private final String desc;
        BmsErrorReason(int mask, String desc) { this.mask = mask; this.desc = desc; }
        public int getMask() { return mask; }
        public String getDesc() { return desc; }
    }
}