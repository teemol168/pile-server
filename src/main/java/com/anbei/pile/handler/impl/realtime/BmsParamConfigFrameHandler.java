package com.anbei.pile.handler.impl.realtime;

import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.FrameHandler;
import com.anbei.pile.handler.impl.realtime.model.BmsParamConfig;
import com.anbei.pile.model.Frame;
import com.anbei.pile.service.ChargeService;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/11 14:03
 */
@Slf4j
@Component
public class BmsParamConfigFrameHandler implements FrameHandler {

    @Autowired
    private DataConverter converter;
    @Autowired
    private ChargeService chargeService;

    @Override
    public byte getFrameType() {
        return FrameType.BMS_PARAM_CONFIG; // 0x17
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] body = frame.getBody();
        if (body == null || body.length < 45) { // 16+7+1+2+2+2+2+1+2+2+2+2+2+2 = 45
            log.warn("7.4 参数配置报文长度不足: {} 字节 (期望 ≥45)", body == null ? 0 : body.length);
            return;
        }

        BmsParamConfig config = parseBmsParamConfig(body);
        log.info("BMS 参数配置 → 桩:{} 枪:{} 最高电压:{}V SOC:{}% 标称能量:{}kWh",
                config.getPileCode(), config.getGunNo(),
                config.getBmsMaxSingleVoltage(), config.getBmsSoc(), config.getBmsNominalEnergy());

        // 保存到 Redis + 数据库 + 推大屏
        chargeService.saveBmsParamConfig(config);
    }

    private BmsParamConfig parseBmsParamConfig(byte[] body) {
        BmsParamConfig c = new BmsParamConfig();
        int offset = 0;

        // 1. 交易流水号 BCD 16
        c.setTransactionId(converter.toBcd(body, offset, 16).trim());
        offset += 16;

        // 2. 桩编号 BCD 7
        c.setPileCode(converter.toBcd(body, offset, 7).trim());
        offset += 7;

        // 3. 枪号 BCD 1
        c.setGunNo((body[offset] & 0x0F));
        offset += 1;

        // 4. BMS 单体最高允许充电电压 BIN 2 ×0.01
        c.setBmsMaxSingleVoltage(converter.toBin(body, offset, 2, 0.01));
        offset += 2;

        // 5. BMS 最高允许充电电流 BIN 2 ×0.1 -400
        c.setBmsMaxChargeCurrent(Math.abs(converter.toBin(body, offset, 2, 0.1) - 400));
        offset += 2;

        // 6. BMS 标称总能量 BIN 2 ×0.1
        c.setBmsNominalEnergy(converter.toBin(body, offset, 2, 0.1));
        offset += 2;

        // 7. BMS 最高允许充电总电压 BIN 2 ×0.1
        c.setBmsMaxTotalVoltage(converter.toBin(body, offset, 2, 0.1));
        offset += 2;

        // 8. BMS 最高允许温度 BIN 1 -50
        c.setBmsMaxTemp((body[offset] & 0xFF) - 50);
        offset += 1;

        // 9. BMS SOC BIN 2 ×0.1
        c.setBmsSoc(converter.toBin(body, offset, 2, 0.1));
        offset += 2;

        // 10. BMS 当前电池电压 BIN 2 ×0.1
        c.setBmsCurrentVoltage(converter.toBin(body, offset, 2, 0.1));
        offset += 2;

        // 11. 电桩最高输出电压 BIN 2 ×0.1
        c.setPileMaxVoltage(converter.toBin(body, offset, 2, 0.1));
        offset += 2;

        // 12. 电桩最低输出电压 BIN 2 ×0.1
        c.setPileMinVoltage(converter.toBin(body, offset, 2, 0.1));
        offset += 2;

        // 13. 电桩最大输出电流 BIN 2 ×0.1 -400
        c.setPileMaxCurrent(converter.toBin(body, offset, 2, 0.1) - 400);
        offset += 2;

        // 14. 电桩最小输出电流 BIN 2 ×0.1 -400
        c.setPileMinCurrent(Math.abs(converter.toBin(body, offset, 2, 0.1) - 400));

        return c;
    }
}