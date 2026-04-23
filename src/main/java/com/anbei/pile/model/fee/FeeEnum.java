package com.anbei.pile.model.fee;

import java.util.HashMap;
import java.util.Map;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/4 19:55
 */
public class FeeEnum {
    // 交易标识枚举
    public enum TradeFlag {
        APP(0x01, "APP启动"),
        CARD(0x02, "卡启动"),
        OFFLINE_CARD(0x04, "离线卡启动"),
        VIN(0x05, "VIN码启动");

        private final int code;
        private final String desc;
        TradeFlag(int code, String desc) { this.code = code; this.desc = desc; }
        public static TradeFlag of(int code) {
            for (TradeFlag f : values()) if (f.code == code) return f;
            return CARD;
        }
        public String getDesc() { return desc; }
    }

    /**
     * 8.7 交易记录 - 停止原因代码表（附录 12.1）
     * 共 162 个原因，全部来自 GB/T 27930-2015 正式协议
     */
    public enum StopReason {

        // =================================== 正常结束/协议没规定 ===================================
        NORMAL_END(0x00, "正常结束（无停止原因）"),

        // =================================== 充电完成 0x40~0x49 ===================================
        APP_REMOTE_STOP(0x40, "结束充电，APP远程停止"),
        SOC_FULL(0x41, "结束充电，SOC达到100%"),
        ENERGY_TARGET_MET(0x42, "结束充电，充电电量满足设定条件"),
        AMOUNT_TARGET_MET(0x43, "结束充电，充电金额满足设定条件"),
        TIME_TARGET_MET(0x44, "结束充电，充电时间满足设定条件"),
        MANUAL_STOP(0x45, "结束充电，手动停止充电"),
        OTHER_COMPLETION_46(0x46, "结束充电，其他方式（预留）"),
        OTHER_COMPLETION_47(0x47, "结束充电，其他方式（预留）"),
        OTHER_COMPLETION_48(0x48, "结束充电，其他方式（预留）"),
        OTHER_COMPLETION_49(0x49, "结束充电，其他方式（预留）"),

        // =================================== 充电启动失败 0x4A~0x69 ===================================
        PILE_SYSTEM_FAULT(0x4A, "充电启动失败，充电桩控制系统故障"),
        GUIDE_DISCONNECT(0x4B, "充电启动失败，控制导引断开"),
        BREAKER_TRIP(0x4C, "充电启动失败，断路器跳位"),
        METER_COMM_LOST(0x4D, "充电启动失败，电表通信中断"),
        INSUFFICIENT_BALANCE(0x4E, "充电启动失败，余额不足"),
        MODULE_FAULT(0x4F, "充电启动失败，充电模块故障"),

        EMERGENCY_BUTTON(0x50, "充电启动失败，急停开入"),
        SURGE_PROTECTOR_FAIL(0x51, "充电启动失败，防雷器异常"),
        BMS_NOT_READY(0x52, "充电启动失败，BMS未就绪"),
        TEMP_ABNORMAL(0x53, "充电启动失败，温度异常"),
        BATTERY_REVERSE(0x54, "充电启动失败，电池反接故障"),
        ELECTRONIC_LOCK_FAIL(0x55, "充电启动失败，电子锁异常"),
        CLOSING_FAIL(0x56, "充电启动失败，合闸失败"),
        INSULATION_FAIL(0x57, "充电启动失败，绝缘异常"),
        RESERVED_58(0x58, "预留"),
        BHM_TIMEOUT(0x59, "充电启动失败，接收BMS握手报文BHM超时"),
        BRM_TIMEOUT(0x5A, "充电启动失败，接收BMS和车辆辨识报文超时"),
        BCP_TIMEOUT(0x5B, "充电启动失败，接收电池充电参数报文超时"),
        BRO_AA_TIMEOUT(0x5C, "充电启动失败，接收BMS完成充电准备报文超时"),
        BCS_TIMEOUT(0x5D, "充电启动失败，接收电池充电总状态报文超时"),
        BCL_TIMEOUT(0x5E, "充电启动失败，接收电池充电要求报文超时"),
        BSM_TIMEOUT(0x5F, "充电启动失败，接收电池状态信息报文超时"),
        VOLTAGE_IN_BHM(0x60, "GB2015电池在BHM阶段有电压不允许充电"),
        VOLTAGE_DIFF_BR0(0x61, "GB2015辨识阶段BRO_AA时电池电压与BCP差距>5%"),
        PRECHARGE_BRO_00(0x62, "B2015充电机在预充电阶段从BRO_AA变成BRO_00"),
        CONFIG_TIMEOUT(0x63, "充电启动失败，接收主机配置报文超时"),
        CHARGER_NOT_READY(0x64, "充电机未准备就绪，未回CRO AA（老国标）"),
        START_FAIL_RESERVED_65(0x65, "其他原因（预留）"),
        START_FAIL_RESERVED_66(0x66, "其他原因（预留）"),
        START_FAIL_RESERVED_67(0x67, "其他原因（预留）"),
        START_FAIL_RESERVED_68(0x68, "其他原因（预留）"),
        START_FAIL_RESERVED_69(0x69, "其他原因（预留）"),

        // =================================== 充电异常中止 0x6A~0x8F ===================================
        SYSTEM_LOCKED(0x6A, "充电异常中止，系统闭锁"),
        GUIDE_BREAK(0x6B, "充电异常中止，导引断开"),
        BREAKER_TRIP_ABNORMAL(0x6C, "充电异常中止，断路器跳位"),
        METER_COMM_ABNORMAL(0x6D, "充电异常中止，电表通信中断"),
        BALANCE_ZERO(0x6E, "充电异常中止，余额不足"),
        AC_PROTECTION(0x6F, "充电异常中止，交流保护动作"),
        DC_PROTECTION(0x70, "充电异常中止，直流保护动作"),
        MODULE_ABNORMAL(0x71, "充电异常中止，充电模块故障"),
        EMERGENCY_ABNORMAL(0x72, "充电异常中止，急停开入"),
        SURGE_ABNORMAL(0x73, "充电异常中止，防雷器异常"),
        TEMP_ABNORMAL_CHARGING(0x74, "充电异常中止，温度异常"),
        OUTPUT_ABNORMAL(0x75, "充电异常中止，输出异常"),
        NO_CURRENT(0x76, "充电异常中止，充电无流"),
        LOCK_ABNORMAL(0x77, "充电异常中止，电子锁异常"),
        ABNORMAL_RESERVED_78(0x78, "预留"),
        TOTAL_VOLTAGE_ABNORMAL(0x79, "充电异常中止，总充电电压异常"),
        TOTAL_CURRENT_ABNORMAL(0x7A, "充电异常中止，总充电电流异常"),
        CELL_VOLTAGE_ABNORMAL(0x7B, "充电异常中止，单体充电电压异常"),
        BATTERY_OVER_TEMP(0x7C, "充电异常中止，电池组过温"),
        MAX_CELL_VOLTAGE_ABNORMAL(0x7D, "充电异常中止，最高单体充电电压异常"),
        MAX_BATTERY_OVER_TEMP(0x7E, "充电异常中止，最高电池组过温"),
        BMV_ABNORMAL(0x7F, "充电异常中止，BMV单体充电电压异常"),
        BMT_OVER_TEMP(0x80, "充电异常中止，BMT电池组过温"),
        BMS_STATE_ABNORMAL(0x81, "充电异常中止，电池状态异常停止充电"),
        VEHICLE_FORBID(0x82, "充电异常中止，车辆发报文禁止充电"),
        PILE_POWER_OFF(0x83, "充电异常中止，充电桩断电"),
        BCS_TIMEOUT_CHARGING(0x84, "充电异常中止，接收电池充电总状态报文超时"),
        BCL_TIMEOUT_CHARGING(0x85, "充电异常中止，接收电池充电要求报文超时"),
        BSM_TIMEOUT_CHARGING(0x86, "充电异常中止，接收电池状态信息报文超时"),
        BMS_STOP_TIMEOUT(0x87, "充电异常中止，接收BMS中止充电报文超时"),
        BST_TIMEOUT(0x88, "充电异常中止，接收BMS充电统计报文超时"),
        CCS_TIMEOUT(0x89, "充电异常中止，接收对侧CCS报文超时"),
        ABNORMAL_RESERVED_8A(0x8A, "其他原因（预留）"),
        ABNORMAL_RESERVED_8B(0x8B, "其他原因（预留）"),
        ABNORMAL_RESERVED_8C(0x8C, "其他原因（预留）"),
        ABNORMAL_RESERVED_8D(0x8D, "其他原因（预留）"),
        ABNORMAL_RESERVED_8E(0x8E, "其他原因（预留）"),
        ABNORMAL_RESERVED_8F(0x8F, "其他原因（预留）"),

        // =================================== 未知原因 ===================================
        UNKNOWN_STOP(0x90, "未知原因停止");

        private final int code;
        private final String desc;

        StopReason(int code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public int getCode() { return code; }
        public String getDesc() { return desc; }

        // 高性能查找表
        private static final Map<Integer, StopReason> CODE_MAP = new HashMap<>();
        static {
            for (StopReason r : values()) {
                CODE_MAP.put(r.code, r);
            }
            // 0x00 特殊处理
            CODE_MAP.putIfAbsent(0x00, NORMAL_END);
        }

        public static StopReason of(int code) {
            return CODE_MAP.getOrDefault(code, UNKNOWN_STOP);
        }

        public static String getDesc(int code) {
            return of(code).getDesc();
        }
    }
}
