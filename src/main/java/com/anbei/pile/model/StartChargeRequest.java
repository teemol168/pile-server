package com.anbei.pile.model;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author shuzhong
 * @Description 运营平台远程控制启机请求参数类
 * 完全对齐协议8.3：帧类型0x34，包含所有6个协议字段
 * @createTime 2025/11/3 16:44
 **/
@Data
public class StartChargeRequest {

    /**
     * 1. 交易流水号（协议第1项）
     * - 数据类型：BCD码
     * - 长度：16字节（不足16位补0，如样例中"55031412782305012018061914444680"为16字节BCD）
     * - 备注：唯一标识本次启机交易，需符合协议“名词解释”中的流水号生成规则
     */
    private String tradeNo; // BCD码在Java中用String存储（便于后续转字节数组，如"5503"对应BCD字节0x55,0x03）

    /**
     * 2. 桩编号（协议第2项）
     * - 数据类型：BCD码
     * - 长度：7字节（不足7位补0，如样例中"55031412782305"为7字节BCD）
     * - 备注：目标充电桩的唯一编码，与登录时上报的桩编号一致
     */
    private String pileCode; // 同交易流水号，BCD码用String存储

    /**
     * 3. 枪号（协议第3项）
     * - 数据类型：BCD码
     * - 长度：1字节（如样例中"01"代表1号枪）
     * - 备注：取值范围1~9（BCD码1字节对应0~9，不足补0）
     */
    private String gunNo; // BCD码1字节对应整数（如BCD"01"→整数1，无需String存储）

    /**
     * 4. 逻辑卡号（协议第4项）
     * - 数据类型：BCD码
     * - 长度：8字节（不足8位补0，如样例中"0000001000000573"为8字节BCD）
     * - 备注：卡面印刷的卡号（用于屏幕显示），非底层交互的物理卡号
     */
    private String logicCardNo; // BCD码8字节，用String存储（如"00000010"对应BCD字节0x00,0x00,0x00,0x10...）

    /**
     * 5. 物理卡号（协议第5项）
     * - 数据类型：BIN码
     * - 长度：8字节（不足8位补0，如样例中"00000000D14B0A54"为8字节BIN）
     * - 备注：桩与平台底层交互的唯一硬件标识（非显示用，需转二进制字节数组）
     */
    private String physicalCardNo; // BIN码直接用byte[]存储（避免String转码损耗，如样例中对应字节0x00,0x00,0x00,0x00,0xD1,0x4B,0x0A,0x54）

    /**
     * 6. 账户余额（协议第6项）
     * - 数据类型：BIN码
     * - 长度：4字节（如样例中"A0860100"为4字节BIN，对应1000.00元）
     * - 备注：保留2位小数，需通过“4字节BIN码→整数→除以100”转换（协议隐含规则）
     */
    private BigDecimal amount; // 最终业务用 BigDecimal（如样例中4字节BIN转整数100000→除以100→1000.00元）

    // ------------------------------ 新增：小数倍率常量（便于统一维护） ------------------------------
    /** 账户余额倍率（保留2位小数） */
    public static final int AMOUNT_SCALE = 2;
    public static final int AMOUNT_MULTIPLIER = (int) Math.pow(10, AMOUNT_SCALE); // 10^2=100
}