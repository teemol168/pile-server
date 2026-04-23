package com.anbei.pile.handler.impl.realtime;

import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.FrameHandler;
import com.anbei.pile.model.Frame;
import com.anbei.pile.model.realtime.HandshakeData;
import com.anbei.pile.service.PileService;
import com.anbei.pile.service.RealTimeService;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.LocalDate;
/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/4 17:09
 */


/**
 * 7.3 充电握手（0x15）
 */
@Slf4j
@Component
public class HandshakeFrameHandler implements FrameHandler {

    @Autowired
    private RealTimeService realTimeService;
    @Autowired
    private DataConverter converter;

    @Override
    public byte getFrameType() {
        return FrameType.HANDSHAKE_RESPONSE; // 0x15
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] body = frame.getBody();
        if (body == null || body.length < 73) { // 16+7+1+3+1+2+2+4+4+1+1+1+3+1+1+17+8 = 75
            log.warn("7.3 握手帧体长度不足: {}", body == null ? 0 : body.length);
            return;
        }

        HandshakeData data = parseHandshake(body);
        log.info("充电握手: pileCode={}, gunNo={}, VIN={}, batteryType={}, capacity={}Ah, voltage={}V",
                data.getPileCode(), data.getGunNo(), data.getVin(),
                data.getBatteryType().getDesc(), data.getRatedCapacity(), data.getRatedVoltage());

        // 保存握手信息（可用于订单匹配、车辆识别）
        realTimeService.saveHandshakeData(data);
    }

    private HandshakeData parseHandshake(byte[] body) {
        HandshakeData data = new HandshakeData();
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

        // 4. BMS 通信协议版本号 BIN 3
        String protocolVersion = parseProtocolVersion(body, offset);
        data.setBmsProtocolVersion(protocolVersion);
        offset += 3;

        // 5. 电池类型 BIN 1
        data.setBatteryType(HandshakeData.BatteryType.of(body[offset] & 0xFF));
        offset += 1;

        // 6. 额定容量 BIN 2 → ×0.1
        data.setRatedCapacity(converter.toBin(body, offset, 2, 0.1));
        offset += 2;

        // 7. 额定总电压 BIN 2 → ×0.1
        data.setRatedVoltage(converter.toBin(body, offset, 2, 0.1));
        offset += 2;

        // 8. 电池厂商名称 BIN 4 → ASCII
        data.setManufacturer(new String(body, offset, 4, StandardCharsets.US_ASCII).trim());
        offset += 4;

        // 9. 电池组序号 BIN 4 → Hex
        data.setBatterySerial(converter.bytesToHex(body, offset, 4));
        offset += 4;

        // 10. 生产年 BIN 1 → 1985 偏移
        data.setManufactureYear((body[offset] & 0xFF) + 1985);
        offset += 1;

        // 11. 生产月 BIN 1
        data.setManufactureMonth(body[offset] & 0xFF);
        offset += 1;

        // 12. 生产日 BIN 1
        data.setManufactureDay(body[offset] & 0xFF);
        offset += 1;

        // 13. 充电次数 BIN 3
        data.setChargeCycles(converter.toBinInt(body, offset, 3, 1.0));
        offset += 3;

        // 14. 产权标识 BIN 1
        data.setOwnership((body[offset] & 0xFF) == 1 ? "自有" : "租赁");
        offset += 1;

        // 15. 预留位 BIN 1
        offset += 1;

        // 16. VIN 码 BIN 17 → ASCII
        data.setVin(new String(body, offset, 17, StandardCharsets.US_ASCII).trim());
        offset += 17;

        // 17. 软件版本号 BIN 8
        String softwareVersion = parseSoftwareVersion(body, offset);
        data.setSoftwareVersion(softwareVersion);

        return data;
    }

    /**
     * 解析 BMS 通信协议版本号 (3字节)
     * 例: 01 00 01 → V1.1
     */
    private String parseProtocolVersion(byte[] data, int offset) {
        int major = data[offset] & 0xFF;           // Byte1
        int minorLow = data[offset + 1] & 0xFF;     // Byte2
        int minorHigh = data[offset + 2] & 0xFF;   // Byte3
        int minor = (minorHigh << 8) | minorLow;

        if (major == 0x01 && minor == 0x0001) {
            return "V1.1";
        }
        return String.format("V%d.%d", major, minor);
    }

    /**
     * 解析 BMS 软件版本号 (8字节)
     * Byte8-6: 预留 FFFFFFH
     * Byte5-4: 年 (2000偏移)
     * Byte3: 月
     * Byte2: 日
     * Byte1: 流水号
     */
    private String parseSoftwareVersion(byte[] data, int offset) {
        // 小端序：低位在前
        int seq = data[offset] & 0xFF;           // Byte1
        int day = data[offset + 1] & 0xFF;       // Byte2
        int month = data[offset + 2] & 0xFF;       // Byte3
        int yearLow = data[offset + 3] & 0xFF;     // Byte4
        int yearHigh = data[offset + 4] & 0xFF;    // Byte5
        int year = (yearHigh << 8) | yearLow;

        // 预留位 Byte6~8 = FFFFFF
        long reserved = 0;
        for (int i = 5; i < 8; i++) {
            reserved |= (data[offset + i] & 0xFFL) << (8 * (i - 5));
        }
        if (reserved != 0xFFFFFFL) {
            log.warn("软件版本预留位非 FFFFFF: 0x{}", Long.toHexString(reserved));
        }

//        LocalDate compileDate = LocalDate.of(year, month, day);
//        return String.format("%s V%d.%02d", compileDate, year, seq);
        try {
            LocalDate compileDate = LocalDate.of(year, month, day);
            return String.format("V%d.%02d (%s)", year % 100, seq, compileDate);
        } catch (DateTimeException e) {
            return String.format("V%d.%02d", year % 100, seq);
        }
    }

}