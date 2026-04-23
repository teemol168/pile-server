package com.anbei.pile.model.db;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/2 13:02
 */
@Data
public class ChargeSession {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 会话编号(协议中的交易流水号)
     */
    private String transactionId;

    /**
     * 桩编码
     */
    private String pileCode;

    /**
     * 枪号(1,2,3...)
     */
    private Integer gunNo;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 关联订单号
     */
    private String orderId;

    /**
     * 充电卡号
     */
    private String cardNo;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 充电时长(秒)
     */
    private Integer durationSeconds;

    /**
     * 起始SOC(%)
     */
    private Integer startSoc;

    /**
     * 结束SOC(%)
     */
    private Integer endSoc;

    /**
     * 起始电量(kWh)
     */
    private BigDecimal startEnergy;

    /**
     * 结束电量(kWh)
     */
    private BigDecimal endEnergy;

    /**
     * 总充电电量(kWh)
     */
    private BigDecimal totalEnergy;

    /**
     * 电费(元)
     */
    private BigDecimal energyFee;

    /**
     * 服务费(元)
     */
    private BigDecimal serviceFee;

    /**
     * 总费用(元)
     */
    private BigDecimal totalFee;

    /**
     * 电价策略ID
     */
    private Long feeStrategyId;

    /**
     * 尖时段电量(kWh)
     */
    private BigDecimal peakEnergy;

    /**
     * 平时段电量(kWh)
     */
    private BigDecimal flatEnergy;

    /**
     * 谷时段电量(kWh)
     */
    private BigDecimal valleyEnergy;

    /**
     * 详细分时段数据(JSON)
     * 可存储为String，或通过ORM框架映射为自定义实体类
     */
    private String detailJson;

    /**
     * 状态:1-充电中,2-已完成,3-已停止,4-异常
     */
    private Integer status;

    /**
     * 停止原因(参考协议)
     */
    private Integer stopReason;

    /**
     * 启动方式:1-APP,2-刷卡,3-离线
     */
    private Integer startType;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间（自动更新）
     */
    private LocalDateTime updateTime;
}