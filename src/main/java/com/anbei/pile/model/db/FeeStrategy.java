package com.anbei.pile.model.db;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/2 12:41
 */

import com.anbei.pile.model.handler.FeeDetailListTypeHandler;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 电价策略实体类
 * 对应数据库表：t_fee_strategy
 */
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;
import java.util.List;

/**
 * 电价策略实体类（对应t_fee_strategy表）
 * 符合《云快充平台协议V1.5.pdf》计费模型定义（{insert\_element\_12\_}、{insert\_element\_13\_}）
 */
@Data
@TableName(value = "t_fee_strategy", autoResultMap = true)
public class FeeStrategy {
    /**
     * 主键ID（自增）
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 策略编码，计费模型BCD编码，2字节
     */
    private String strategyCode;

    /**
     * 策略名称
     */
    private String name;

    /**
     * 适用地区（协议支持区域化计费模型{
     */
    private String region;

    /**
     * 策略描述
     */
    private String description;

    /**
     * 电价明细配置JSON（指定格式：尖峰平谷时段、电费、服务费）
     * 映射为List<FeeDetail>，避免直接操作JSON字符串
     */
    @TableField(value = "fee_detail_json", typeHandler = FeeDetailListTypeHandler.class)
    private List<FeeDetail> feeDetailJson;

    /**
     * 生效日期（协议要求计费模型需明确生效范围{insert\_element\_16\_}）
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date effectiveDate;

    /**
     * 失效日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date expireDate;

    /**
     * 状态：1启用，0禁用（协议中禁用策略不参与计费{insert\_element\_17\_}）
     */
    private Integer status;

    /**
     * 创建时间（自动填充）
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8") // 补充时区，避免解析偏差
    private Date createTime;

    /**
     * 更新时间（自动更新）
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8") // 补充时区，避免解析偏差
    private Date updateTime;


    /**
     * 嵌套类：电价明细（对应fee_detail_json中的单个时段对象）
     */
    @Data
    public static class FeeDetail {
        /**
         * 时段类型：尖、峰、平、谷（协议中计费模型核心时段分类{insert\_element\_18\_}）
         */
        private String type;

        /**
         * 电费单价（元/kWh，协议要求精确到五位小数，此处保留两位符合业务习惯）
         */
        private BigDecimal price;

        /**
         * 服务费单价（元/kWh，协议V1.3版本新增费率拆分要求{insert\_element\_19\_}）
         */
        private BigDecimal servicePrice;

        /**
         * 时段范围列表（每个时段的起止时间）
         */
        private List<TimePeriod> periods;
    }


    /**
     * 嵌套类：时段范围（对应FeeDetail中的periods数组）
     */
    @Data
    public static class TimePeriod {
        /**
         * 时段开始时间（格式：HH:mm）
         */
        private String start;

        /**
         * 时段结束时间（格式：HH:mm，支持跨天如"21:00"-"08:00"）
         */
        private String end;
    }
}