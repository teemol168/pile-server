package com.anbei.pile.model.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * @author shuzhong
 * @Description 充电桩信息
 * @createTime 2025/11/1 10:23
 */

@Data
@TableName("t_pile")
public class Pile {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 充电桩编码（BCD码转字符串）
     */
    private String pileCode;

    /**
     * 所属充电站ID
     */
    private Long stationId;

    /**
     * 桩名称
     */
    private String name;

    /**
     * 桩类型：0=交流桩，1=直流桩
     */
    private Integer type;

    /**
     * 枪数量
     */
    private Integer gunCount;

    /**
     * 协议版本
     */
    private String protocolVersion;

    /**
     * 软件版本号
     */
    private String softwareVersion;

    /**
     * 安装位置或编号
     */
    private String installPosition;

    /**
     * 状态: ONLINE(在线), OFFLINE(离线), CHARGING(充电中), FAULT(故障)
     */
    private String status;

    /**
     * 最后心跳时间
     */
    private Date lastHeartbeat;

    /**
     * 最后登录时间
     */
    private Date lastLogin;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}