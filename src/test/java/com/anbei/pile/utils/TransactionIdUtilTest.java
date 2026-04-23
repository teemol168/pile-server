package com.anbei.pile.utils;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/3 17:15
 */


class TransactionIdUtilTest {

    @Test
    void testGenerateTransactionId() {
        String pileCode = "3201060001923";
        int gunNo = 1;
        LocalDateTime time = LocalDateTime.of(2020, 1, 6, 18, 3, 42);

        String transactionId = TransactionIdUtil.generate(pileCode, gunNo, time);
        System.out.println("生成的交易流水号: " + transactionId);
        // 输出: 32010600019236012001061803420001

        // 示例2：解析交易流水号
        TransactionIdUtil.TransactionId parsed = TransactionIdUtil.parse(transactionId);
        System.out.println("解析结果: " + parsed);
        // 输出: TransactionId{pileCode='3201060001923', gunNo=1, time=2020-01-06T18:03:42, sequence=1}

        // 示例3：验证协议示例
        String exampleId = "32010600019236012001061803423060";
        if (TransactionIdUtil.isValid(exampleId)) {
            TransactionIdUtil.TransactionId exampleParsed = TransactionIdUtil.parse(exampleId);
            System.out.println("协议示例解析: " + exampleParsed);
            // 输出: TransactionId{pileCode='3201060001923', gunNo=1, time=2020-01-06T18:03:42, sequence=12384}
        }
    }
}