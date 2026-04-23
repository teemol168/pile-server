package com.anbei.pile.model.db;


/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/2 12:59
 */

import lombok.Data;

import java.time.LocalDate;
import java.util.Date;

/**
 * 充电桩与电价策略绑定实体类
 * 对应数据库表：t_pile_fee_strategy
 */
@Data
public class PileFeeStrategy {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 充电桩ID（关联t_pile表的pileCode）
     */
    private String pileCode;

    /**
     * 价格策略ID（关联t_fee_strategy表的id）
     */
    private Long feeStrategyId;

    /**
     * 绑定类型: 1=人工设置, 2=区域默认
     */
    private Integer bindType;

    /**
     * 生效日期
     */
    private LocalDate effectiveDate;

    /**
     * 失效日期
     */
    private LocalDate expireDate;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间（自动更新）
     */
    private Date updateTime;
}