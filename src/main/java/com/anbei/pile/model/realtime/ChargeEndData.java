package com.anbei.pile.model.realtime;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author shuzhong
 * @Description充电结束报文 0x19
 * @createTime 2025/11/4 17:27
 */
@Data
public class ChargeEndData {
    private String transactionId;
    private String pileCode;
    private int gunNo;
    /**
     * 充电结束 SOC,1%/位， 0%偏移量；数据范围： 0~100%
     */
    private int stopSoc;                    // %
    /**
     * 单体最低电压
     */
    private double minCellVoltage;          // V
    /**
     * 单体最高电压
     */
    private double maxCellVoltage;          // V
    /**
     * BMS 动力蓄电池最低温度, -50 ºC 偏移量
     * */
    private int minTemp;                    // °C
    /**
     * BMS 动力蓄电池最高温度,1ºC/位， -50 ºC 偏移量；数据范围： -50 ºC ~+200 ºC
     * */
    private int maxTemp;                    // °C

    /**
     *电桩累计充电时间 1 min/位， 0 min 偏移量；数据范围： 0~600 min
     */
    private double chargeMinutes;           // min
    /**
     * 输出能量 0.1 kWh/位， 0 kWh 偏移量；数据范围： 0~1000 kWh
     */
    private double outputEnergy;            // kWh
    /**
     * 充 电 机编 号， 1/ 位， 1 偏移量 ，数 据范 围 ： 0 ～0xFFFFFFFF
     */
    private double chargerId;                 // 充电机编号
    private LocalDateTime reportTime = LocalDateTime.now();
}