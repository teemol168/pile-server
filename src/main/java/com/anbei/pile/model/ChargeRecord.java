package com.anbei.pile.model;

import lombok.Data;

/**
 * @author shuzhong
 * @Description 充电记录
 * @createTime 2025/10/21 21:01
 */

@Data
public class ChargeRecord {
    private String transactionId; // 交易流水号
    private String pileId;
    private int gunId;
    private String startTime; // CP56Time2a格式
    private String endTime;
    private double totalEnergy; // 总电量（kWh）
    private double totalCost;  // 总费用（元）
}