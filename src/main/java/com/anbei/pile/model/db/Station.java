package com.anbei.pile.model.db;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author shuzhong
 * @Description * 充电站实体类 对应数据库表：t_station
 * @createTime 2025/11/1 13:52
 */
@Data
@TableName("t_station")
public class Station {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 充电站编码
     */
    private String stationCode;

    /**
     * 充电站名称
     */
    private String name;

    /**
     * 所属运营商
     */
    private String operator;

    /**
     * 省份
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 区县
     */
    private String district;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 经度（数据库 decimal(10,6) 对应 Java BigDecimal）
     */
    private BigDecimal longitude;

    /**
     * 纬度（数据库 decimal(10,6) 对应 Java BigDecimal）
     */
    private BigDecimal latitude;

    /**
     * 站点默认电价策略ID
     */
    private Long feeStrategyId;

    /**
     * 状态：NORMAL（正常）、MAINTENANCE（维护中）、OFFLINE（下线）
     */
    private String status;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间（自动更新）
     */
    private Date updateTime;
}