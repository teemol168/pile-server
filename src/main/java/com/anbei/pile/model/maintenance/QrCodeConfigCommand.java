package com.anbei.pile.model.maintenance;
import lombok.Builder;
import lombok.Data;
/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/11 19:25
 */

@Builder
@Data
public class QrCodeConfigCommand {
    private String pileCode;     // 7位 BCD
    private int format;          // 0 or 1
    private String prefix;       // ASCII，如 "www.baidu.com?No="
}