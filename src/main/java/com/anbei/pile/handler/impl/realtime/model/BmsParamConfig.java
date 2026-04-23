package com.anbei.pile.handler.impl.realtime.model;

import lombok.Data;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/11 14:02
 */

@Data
public class BmsParamConfig {
    private String transactionId;
    private String pileCode;
    private Integer gunNo;

    // BMS 参数
    private Double bmsMaxSingleVoltage;    // 单体最高允许充电电压 ×0.01
    private Double bmsMaxChargeCurrent;   // 最高允许充电电流 ×0.1 -400
    private Double bmsNominalEnergy;      // 标称总能量 ×0.1
    private Double bmsMaxTotalVoltage;     // 最高允许充电总电压 ×0.1
    private Integer bmsMaxTemp;           // 最高允许温度 -50
    private Double bmsSoc;                // SOC ×0.1
    private Double bmsCurrentVoltage;     // 当前电池电压 ×0.1

    // 电桩参数
    private Double pileMaxVoltage;        // 最高输出电压 ×0.1
    private Double pileMinVoltage;        // 最低输出电压 ×0.1
    private Double pileMaxCurrent;        // 最大输出电流 ×0.1 -400
    private Double pileMinCurrent;        // 最小输出电流 ×0.1 -400
}