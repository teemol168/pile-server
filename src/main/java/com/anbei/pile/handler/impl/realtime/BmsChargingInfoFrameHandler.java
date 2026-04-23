package com.anbei.pile.handler.impl.realtime;

import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.FrameHandler;
import com.anbei.pile.handler.impl.realtime.model.BmsChargingInfo;
import com.anbei.pile.model.Frame;
import com.anbei.pile.service.ChargeService;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/11 15:57
 */
@Slf4j
@Component
public class BmsChargingInfoFrameHandler implements FrameHandler {

    @Autowired
    private DataConverter converter;
    @Autowired
    private ChargeService chargeService;

    @Override
    public byte getFrameType() {
        return FrameType.BMS_CHARGING_INFO; // 0x25
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] body = frame.getBody();
        if (body == null || body.length < 31) { // 16+7+1+1+1+1+1+1 + 2×7 + 2 = 31
            log.warn("7.10 BMS充电过程信息长度不足: {} 字节 (期望 ≥31)", body == null ? 0 : body.length);
            return;
        }

        BmsChargingInfo info = parseBmsChargingInfo(body);
        log.info("BMS充电过程 → 桩:{} 枪:{} 最高温度:{}℃ 最低温度:{}℃ SOC状态:{} 充电允许:{}",
                info.getPileCode(), info.getGunNo(),
                info.getMaxBatteryTemp(), info.getMinBatteryTemp(),
                info.getSocStatus().getDesc(), info.isChargingAllowed() ? "是" : "否");

        chargeService.saveBmsChargingInfo(info);
    }

    private BmsChargingInfo parseBmsChargingInfo(byte[] body) {
        BmsChargingInfo c = new BmsChargingInfo();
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

        // 4. 最高单体电压编号 BIN 1 → 1~256
        c.setMaxVoltageCellId((body[offset] & 0xFF) + 1);
        offset += 1;

        // 5. 最高温度 BIN 1 → -50 偏移
        c.setMaxBatteryTemp((body[offset] & 0xFF) - 50);
        offset += 1;

        // 6. 最高温度检测点编号 BIN 1 → 1~128
        c.setMaxTempProbeId((body[offset] & 0xFF) + 1);
        offset += 1;

        // 7. 最低温度 BIN 1 → -50 偏移
        c.setMinBatteryTemp((body[offset] & 0xFF) - 50);
        offset += 1;

        // 8. 最低温度检测点编号 BIN 1 → 1~128
        c.setMinTempProbeId((body[offset] & 0xFF) + 1);
        offset += 1;

        // 9~15: 位图状态 BIN 2 位 × 7 = 14 位 = 2 字节
        int status1 = body[offset] & 0xFF;
        int status2 = body[offset + 1] & 0xFF;
        int statusBits = (status2 << 8) | status1; // 小端序
        offset += 2;

        c.setVoltageStatus(extractBits(statusBits, 0, 2));
        c.setSocStatus(extractBits(statusBits, 2, 2));
        c.setCurrentStatus(extractBits(statusBits, 4, 2));
        c.setBatteryTempStatus(extractBits(statusBits, 6, 2));
        c.setInsulationStatus(extractBits(statusBits, 8, 2));
        c.setConnectorStatus(extractBits(statusBits, 10, 2));
        c.setChargingAllowed(extractBits(statusBits, 12, 2).getCode() == 1);

        // 16. 预留位 BIN 2 → 应为 00

        return c;
    }

    private BmsChargingInfo.Status extractBits(int bits, int start, int len) {
        int value = (bits >> start) & ((1 << len) - 1);
        return BmsChargingInfo.Status.of(value);
    }
}