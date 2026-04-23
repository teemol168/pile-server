package com.anbei.pile.model.db;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/2 12:40
 */

import lombok.Data;

import java.util.Date;

/**
 * 充电枪信息实体类
 * 对应数据库表：t_pile_gun
 */
@Data
public class PileGun {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 充电桩编码（关联t_pile表的pile_id）
     */
    private String pileId;

    /**
     * 枪号（1,2…）
     */
    private Integer gunNo;

    /**
     * 状态: IDLE(空闲), CHARGING(充电中), FAULT(故障)
     */
    private String status;

    /**
     * 最近交易会话号
     */
    private String lastTransactionId;

    /**
     * 更新时间（自动更新）
     */
    private Date updateTime;
}