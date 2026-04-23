package com.anbei.pile.service;

import cn.hutool.json.JSONUtil;
import com.anbei.pile.model.fee.TradeRecord;
import com.anbei.pile.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/4 19:57
 */

@Slf4j
@Service
public class BillService {
    public void processTradeRecord(TradeRecord record) {
        log.info("处理账单: {}", JacksonUtil.toJson(record));
    }
}
