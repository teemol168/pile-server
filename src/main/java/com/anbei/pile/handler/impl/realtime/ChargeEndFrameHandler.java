package com.anbei.pile.handler.impl.realtime;
import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.FrameHandler;
import com.anbei.pile.model.Frame;
import com.anbei.pile.model.realtime.ChargeEndData;
import com.anbei.pile.service.RealTimeService;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
/**
 * @author shuzhong
 * @Description
 * 7.5 充电结束（0x19）
 * @createTime 2025/11/4 17:27
 */

@Slf4j
@Component
public class ChargeEndFrameHandler implements FrameHandler {

    @Autowired
    private RealTimeService realTimeService;
    @Autowired
    private DataConverter converter;

    @Override
    public byte getFrameType() {
        return FrameType.CHARGE_END_RESPONSE; // 0x19
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] body = frame.getBody();
        if (body == null || body.length < 39) { // 16+7+1+1+2+2+1+1+2+2+4 = 39
            log.warn("7.5 充电结束帧体长度不足: {}", body == null ? 0 : body.length);
            return;
        }

        ChargeEndData data = parseChargeEnd(body);
        log.info("充电结束: pileCode={}, gunNo={}, transactionId={}, soc={}%, energy={}kWh, duration={}min",
                data.getPileCode(), data.getGunNo(), data.getTransactionId(),
                data.getStopSoc(), data.getOutputEnergy(), data.getChargeMinutes());

        // 关闭订单，保存最终数据
        realTimeService.finishCharge(data);
    }

    private ChargeEndData parseChargeEnd(byte[] body) {
        ChargeEndData data = new ChargeEndData();
        int offset = 0;

        // 1. 交易流水号 BCD 16
        data.setTransactionId(converter.toBcd(body, offset, 16).trim());
        offset += 16;

        // 2. 桩编号 BCD 7
        data.setPileCode(converter.toBcd(body, offset, 7).trim());
        offset += 7;

        // 3. 枪号 BCD 1
        data.setGunNo((body[offset] & 0xFF) % 10);
        offset += 1;

        // 4. BMS 中止 SOC BIN 1 → ×1
        data.setStopSoc(body[offset] & 0xFF);
        offset += 1;

        // 5. 单体最低电压 BIN 2 → ×0.01
        data.setMinCellVoltage(converter.toBin(body, offset, 2, 0.01));
        offset += 2;

        // 6. 单体最高电压 BIN 2 → ×0.01
        data.setMaxCellVoltage(converter.toBin(body, offset, 2, 0.01));
        offset += 2;

        // 7. 最低温度 BIN 1 → -50
        data.setMinTemp((body[offset] & 0xFF) - 50);
        offset += 1;

        // 8. 最高温度 BIN 1 → -50
        data.setMaxTemp((body[offset] & 0xFF) - 50);
        offset += 1;

        // 9. 累计充电时间 BIN 2 → min
        data.setChargeMinutes(converter.toBin(body, offset, 2, 1.0));
        offset += 2;

        // 10. 输出能量 BIN 2 → ×0.1
        data.setOutputEnergy(converter.toBin(body, offset, 2, 0.1));
        offset += 2;

        // 11. 充电机编号 BIN 4 → 1 偏移
        double chargerId = converter.toBin(body, offset, 4, 1.0);
        data.setChargerId(chargerId >= 1 ? chargerId : 0);
        // 注意：协议说“1 偏移量”，即 0 表示无效，1 表示编号 1

        return data;
    }
}