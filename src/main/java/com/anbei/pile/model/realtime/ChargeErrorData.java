package com.anbei.pile.model.realtime;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/4 19:28
 */
@Data
public class ChargeErrorData {
    private String transactionId;
    private String pileCode;
    private int gunNo;
    private List<String> errorMessages;
    private LocalDateTime reportTime = LocalDateTime.now();

    public boolean hasCriticalError() {
        return errorMessages.stream().anyMatch(msg ->
                msg.contains("辨识报文超时") ||
                        msg.contains("完成充电准备报文超时") ||
                        msg.contains("中止充电报文超时")
        );
    }
}