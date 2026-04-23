package com.anbei.pile.handler.impl.fee;

import cn.hutool.json.JSONUtil;
import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.codec.FeeUtil;
import com.anbei.pile.model.db.FeeStrategy;
import com.anbei.pile.service.FeeStrategyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/8 0:26
 */

@Slf4j
@Component
public class FeeResponseBuilder {

    @Autowired
    private DataConverter converter;
    @Autowired
    private FeeStrategyService feeStrategyService;
    public byte[] buildCommand4getfee(String pileCode) {
        FeeStrategy feeStrategy = feeStrategyService.selectStrategyByPileId(pileCode);
        if (feeStrategy == null || feeStrategy.getFeeDetailJson() == null) {
            log.warn("无有效计费策略: pileCode={}", pileCode);
            return new byte[90];
        }
        log.info("计费模型应答: pileCode={}, strategy={}", pileCode, JSONUtil.toJsonStr(feeStrategy));
        byte[] body = new byte[90];
        int offset = 0;

        // 1. 桩编号 BCD 7字节
        System.arraycopy(converter.fromBcd(pileCode, 7), 0, body, offset, 7);
        offset += 7;

        // 2. 计费模型编码 BCD 2字节 → 01 00
        System.arraycopy(converter.fromBcd(feeStrategy.getStrategyCode(), 2), 0, body, offset, 2);
        offset += 2;

        // 3. 8个费率（尖电、尖服、峰电、峰服、平电、平服、谷电、谷服）
        BigDecimal[] rates = new BigDecimal[8];
        Arrays.fill(rates, BigDecimal.ZERO);

        for (FeeStrategy.FeeDetail detail : feeStrategy.getFeeDetailJson()) {
            BigDecimal price = detail.getPrice() == null ? BigDecimal.ZERO : detail.getPrice();
            BigDecimal service = detail.getServicePrice() == null ? BigDecimal.ZERO : detail.getServicePrice();

            switch (detail.getType()) {
                case "尖": rates[0] = price;     rates[1] = service; break;
                case "峰": rates[2] = price;     rates[3] = service; break;
                case "平": rates[4] = price;     rates[5] = service; break;
                case "谷": rates[6] = price;     rates[7] = service; break;
            }
        }

        for (BigDecimal rate : rates) {
            long intVal = rate.setScale(5, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100000))
                    .longValue();
            FeeUtil.writeLittleEndian(body, offset,(int) intVal);
            offset += 4;
        }

        // 4. 计损比例
        body[offset++] = 0x00;

        // 5. 48 个半小时时段（0=尖,1=峰,2=平,3=谷）
        for (int i = 0; i < 48; i++) {
            int hour = i / 2;
            int minute = (i % 2) * 30;
            String timeStr = String.format("%02d:%02d", hour, minute);

            byte typeCode = 3; // 默认谷

            for (FeeStrategy.FeeDetail detail : feeStrategy.getFeeDetailJson()) {
                if (detail.getPeriods() == null) continue;

                for (FeeStrategy.TimePeriod p : detail.getPeriods()) {
                    if (FeeUtil.isTimeInPeriodInclusive(timeStr, p.getStart(), p.getEnd())) {
                        typeCode = FeeUtil.getTypeCode(detail.getType());
                        break;
                    }
                }
                if (typeCode != 3) break;
            }
            body[offset++] = typeCode;
        }

        return body;
    }
}
