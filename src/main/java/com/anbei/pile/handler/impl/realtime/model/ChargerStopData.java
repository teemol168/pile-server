package com.anbei.pile.handler.impl.realtime.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/8 14:07
 */
@Data
public class ChargerStopData {
    private String transactionId;
    private String pileCode;
    private int gunNo;

    private List<String> stopReasons = new ArrayList<>();
    private List<String> faultReasons = new ArrayList<>();
    private List<String> errorReasons = new ArrayList<>();

    public void addStopReason(String reason) { stopReasons.add(reason); }
    public void addFaultReason(String reason) { faultReasons.add(reason); }
    public void addErrorReason(String reason) { errorReasons.add(reason); }

    public String getAllReasons() {
        return String.format("中止原因[%s] 故障[%s] 错误[%s]",
                String.join(",", stopReasons),
                String.join(",", faultReasons),
                String.join(",", errorReasons));
    }

    /** 充电机中止原因（1字节）
     * 协议没指定对应位数的值，如 达到充电机设定的条件中止：1-2 位——达到充电机设定的条件中止？
     */
    public enum ChargerStopReason {
        REACH_TARGET(0b00000001, "达到充电机设定的条件中止"),
        MANUAL_STOP(0b00000100, "人工中止"),
        ABNORMAL_STOP(0b00010000, "异常中止"),
        BMS_STOP(0b01000000, "BMS主动中止");

        private final int mask;
        private final String desc;
        ChargerStopReason(int mask, String desc) { this.mask = mask; this.desc = desc; }
        public int getMask() { return mask; }
        public String getDesc() { return desc; }
    }

    // 故障原因（2字节）
    public enum ChargerFaultReason {
        OVER_TEMP(0b0000000000000001, "充电机过温故障"),
        CONNECTOR_FAULT(0b0000000000000100, "充电连接器故障"),
        INTERNAL_OVER_TEMP(0b0000000000010000, "充电机内部过温故障"),
        CANNOT_TRANSFER(0b0000000001000000, "所需电量不能传送"),
        EMERGENCY_STOP(0b0000000100000000, "充电机急停故障"),
        OTHER_FAULT(0b0000010000000000, "其他故障");

        private final int mask;
        private final String desc;
        ChargerFaultReason(int mask, String desc) { this.mask = mask; this.desc = desc; }
        public int getMask() { return mask; }
        public String getDesc() { return desc; }
    }

    // 错误原因（1字节）
    public enum ChargerErrorReason {
        CURRENT_MISMATCH(0b00000001, "电流不匹配"),
        VOLTAGE_ABNORMAL(0b00000100, "电压异常");

        private final int mask;
        private final String desc;
        ChargerErrorReason(int mask, String desc) { this.mask = mask; this.desc = desc; }
        public int getMask() { return mask; }
        public String getDesc() { return desc; }
    }
}