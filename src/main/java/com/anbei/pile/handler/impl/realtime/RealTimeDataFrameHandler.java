package com.anbei.pile.handler.impl.realtime;

import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.FrameHandler;
import com.anbei.pile.model.Frame;
import com.anbei.pile.model.realtime.PileGunRealtime;
import com.anbei.pile.service.RealTimeService;
import com.anbei.pile.utils.JacksonUtil;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.BitSet;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/10/21 21:11
 */

@Slf4j
@Component
public class RealTimeDataFrameHandler implements FrameHandler {
    @Autowired
    private RealTimeService realTimeService;
    @Autowired
    private DataConverter converter;

    @Override
    public byte getFrameType() {
        return FrameType.REALTIME_DATA_REPORT; // 0x13
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] body = frame.getBody();
        if (body == null || body.length < 56) { // 16+7+1+1+1+1+2+2+1+8+1+1+2+2+4+4+4+2 = 56
            log.warn("7.2 实时数据帧体长度不足: {}", body == null ? 0 : body.length);
            return;
        }

        PileGunRealtime data = parseRealtimeData(body);
        log.info("实时监测: realTimeDaa={}", JacksonUtil.toJson(data));

        // 保存到数据库 / Redis / Kafka
//        realTimeService.saveRealtimeData(data);

        // 变位上送：与上一次数据对比，变化字段触发告警或推送
        realTimeService.checkAndPushChange(data);
    }

    private PileGunRealtime parseRealtimeData(byte[] body) {
        PileGunRealtime data = new PileGunRealtime();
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

        // 4. 状态 BIN 1
        data.setStatus(body[offset] & 0xFF);
        offset += 1;

        // 5. 枪是否归位 BIN 1
        data.setGunReturned(body[offset] & 0xFF);
        offset += 1;

        // 6. 是否插枪 BIN 1
        data.setGunConnected(body[offset] & 0xFF);
        offset += 1;

        // 7. 输出电压 BIN 2 → ×0.1
        data.setVoltage(converter.toBin(body, offset, 2, 0.1));
        offset += 2;

        // 8. 输出电流 BIN 2 → ×0.1
        data.setCurrent(converter.toBin(body, offset, 2, 0.1));
        offset += 2;

        // 9. 枪线温度 BIN 1 → -50
        data.setGunTemp((body[offset] & 0xFF) - 50);
        offset += 1;

        // 10. 枪线编码 BIN 8，按标识符处理
        data.setGunCode(converter.bytesToHex(body, offset, 8));
        offset += 8;

        // 11. SOC BIN 1
        data.setSoc(body[offset] & 0xFF);
        offset += 1;

        // 12. 电池最高温度 BIN 1 → -50
        data.setBatteryMaxTemp((body[offset] & 0xFF) - 50);
        offset += 1;

        // 13. 累计充电时间 BIN 2
        data.setChargedMinutes(converter.toBinInt(body, offset, 2, 1.0));
        offset += 2;

        // 14. 剩余时间 BIN 2
        data.setRemainMinutes(converter.toBinInt(body, offset, 2, 1.0));
        offset += 2;

        // 15. 充电度数 BIN 4 → ×0.0001
        data.setEnergy(converter.toBin(body, offset, 4, 0.0001));
        offset += 4;

        // 16. 计损充电度数 BIN 4 → ×0.0001
        data.setLossEnergy(converter.toBin(body, offset, 4, 0.0001));
        offset += 4;

        // 17. 已充金额 BIN 4 → ×0.0001
        data.setChargedAmount(converter.toBinBigDecimal(body, offset, 4, 0.0001));
        offset += 4;

        data.setFaultBits(converter.toBinInt(body, offset, 2,1.0));
        // 18. 硬件故障 BIN 2 → BitSet
        int fault1 = body[offset] & 0xFF;
        int fault2 = body[offset + 1] & 0xFF;
        data.setFaultDesc(parseHardwareFaults(fault1, fault2));

        return data;
    }

    private String parseHardwareFaults(int low, int high) {
        BitSet bits = BitSet.valueOf(new long[]{(high << 8) | low});
        StringBuilder sb = new StringBuilder();
        for (PileGunRealtime.HardwareFault fault : PileGunRealtime.HardwareFault.values()) {
            if (bits.get(fault.getBit())) {
                sb.append(fault.getDesc()).append(";");
            }
        }
        return sb.length() > 0 ? sb.toString() : "无";
    }
}