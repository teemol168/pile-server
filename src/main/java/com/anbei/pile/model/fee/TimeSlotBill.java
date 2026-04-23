package com.anbei.pile.model.fee;

import lombok.Data;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/4 19:53
 */
@Data
public class TimeSlotBill {
    private double unitPrice;      // 元/kWh，×0.00001
    private double energy;         // kWh，×0.0001
    private double lossEnergy;     // kWh，×0.0001
    private double amount;         // 元，×0.0001
}