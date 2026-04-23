package com.anbei.pile.model.fee;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/4 19:54
 */
@Data
public class TradeRecord {
    private String transactionId;
    private String pileCode;
    private int gunNo;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    /**
     * 四段分时:尖
     */
    private TimeSlotBill tip;
    /**
     * 四段分时:峰
     */
    private TimeSlotBill peak;
    /**
     * 四段分时:平
     */
    private TimeSlotBill flat;
    /**
     * 四段分时:谷
     */
    private TimeSlotBill valley;
    /**
     * 电表总起值
     */
    private double meterStart;
    private double meterEnd;

    /**
     * 总电量
     */
    private double totalEnergy;
    private double totalLossEnergy;
    private BigDecimal totalAmount;
    /**
     * VIN码,此处 VIN 码和充电时 VIN  码不同，正序直接上传，无需补 0和反序
     */
    private String vin;
    /**
     * 交易标识
     */
    private FeeEnum.TradeFlag tradeFlag;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime tradeTime;
    private FeeEnum.StopReason stopReason;
    private String cardNo;
    private LocalDateTime uploadTime = LocalDateTime.now();
}