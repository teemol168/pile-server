package com.anbei.pile.model;

import lombok.Data;

/**
 * @author shuzhong
 * @Description 不少command body have only pileCode, gunNo
 * 如：读取实时数据 012  完全对齐协议8.5：帧类型0x36，
 * @createTime 2025/11/3 16:44
 **/
@Data
public class PileBase {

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

}