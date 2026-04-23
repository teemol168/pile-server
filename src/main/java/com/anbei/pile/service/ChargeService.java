package com.anbei.pile.service;

import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.codec.FeeUtil;
import com.anbei.pile.codec.FrameCodec;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.ChannelManager;
import com.anbei.pile.handler.impl.fee.FeeResponseBuilder;
import com.anbei.pile.handler.impl.realtime.model.BmsChargingInfo;
import com.anbei.pile.handler.impl.realtime.model.BmsParamConfig;
import com.anbei.pile.model.ChargeRecord;
import com.anbei.pile.model.Frame;
import com.anbei.pile.model.StartChargeRequest;
import com.anbei.pile.model.PileBase;
import com.anbei.pile.model.db.FeeStrategy;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

import static com.anbei.pile.codec.FeeUtil.*;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/10/21 21:03
 */

@Slf4j
@Service
public class ChargeService {
    @Autowired
    private ChannelManager channelManager;
    @Autowired
    private DataConverter converter;
    @Autowired
    private FrameCodec codec;
    @Autowired
    private FeeResponseBuilder feeResponseBuilder;

    @Autowired
    RedisService redis;

    private final List<ChargeRecord> records = new CopyOnWriteArrayList<>();

    /**
     * 组装启机命令体（协议8.3，含账户余额小数转换），
     * 在之前应该把 request check好
     */
    public byte[] buildCommandBody(StartChargeRequest request) {
        // 1. 初始化命令体（总长度=16+7+1+8+8+4=44字节）
        byte[] body = new byte[44];
        int offset = 0;

        // ------------------------------ 2. 组装前5个字段（略，同之前逻辑） ------------------------------
        // 交易流水号（16字节BCD）
        System.arraycopy(converter.fromBcd(request.getTradeNo(), 16), 0, body, offset, 16);
        offset += 16;
        // 桩编号（7字节BCD）
        System.arraycopy(converter.fromBcd(request.getPileCode(), 7), 0, body, offset, 7);
        offset += 7;
        // 枪号（1字节BCD）
        System.arraycopy(converter.fromBcd(request.getGunNo(), 1), 0, body, offset, 1);
        offset += 1;
        // 逻辑卡号（8字节BCD）
        System.arraycopy(converter.fromBcd(request.getLogicCardNo(), 8), 0, body, offset, 8);
        offset += 8;
        // 物理卡号（8字节BIN）
        System.arraycopy(converter.fromBinHex(request.getPhysicalCardNo(),8), 0, body, offset, 8);
        offset += 8;

        // 6. 账户余额（BigDecimal → long，自动高位补0）
        System.arraycopy(converter.fromBinBigDecimal(request.getAmount(), 4,0.01), 0, body, offset, 4);

        return body;
    }

    /**
     * 开始充电
     */
    public void startCharge(StartChargeRequest req) {
        Channel ch = channelManager.getChannel(req.getPileCode());
        if (ch == null || !ch.isActive()) {
            throw new RuntimeException("充电桩不在线: " + req.getPileCode());
        }

        Frame frame = new Frame();
        frame.setFrameType(FrameType.CHARGE_START_REQUEST_PLATFORM);
        frame.setSequence((short) 1);

        byte[] body = buildCommandBody(req);
        frame.setBody(body);

        ch.writeAndFlush(Unpooled.wrappedBuffer(codec.encode(frame)));
        log.info("🚀 下发启动充电命令: pileCode={}, tradeNo={}", req.getPileCode(), req.getTradeNo());
    }

    /**
     * 停止充电
     */
    public void stopCharge(PileBase req) {
        Channel ch = channelManager.getChannel(req.getPileCode());
        if (ch == null || !ch.isActive()) {
            throw new RuntimeException("充电桩不在线: " + req.getPileCode());
        }

        Frame frame = new Frame();
        frame.setFrameType(FrameType.CHARGE_STOP_REQUEST);
        frame.setSequence((short) 1);

        byte[] body = buildStopCommandBody(req);
        frame.setBody(body);

        ch.writeAndFlush(Unpooled.wrappedBuffer(codec.encode(frame)));
        log.info("🚀 下发停机充电命令: pileCode={}, gunNo={}", req.getPileCode(), req.getGunNo());
    }

    public byte[] buildStopCommandBody(PileBase request) {
        byte[] body = new byte[8];
        int offset = 0;

        System.arraycopy(converter.fromBcd(request.getPileCode(), 7), 0, body, offset, 7);
        offset += 7;
        // 枪号（1字节BCD）
        System.arraycopy(converter.fromBcd(request.getGunNo(), 1), 0, body, offset, 1);

        return body;
    }

    /**
     * 设置计费模型 0x58
     */
    public void sendCommand4setfee(PileBase req) {
        Channel ch = channelManager.getChannel(req.getPileCode());
        if (ch == null || !ch.isActive()) {
            throw new RuntimeException("充电桩不在线: " + req.getPileCode());
        }

        Frame frame = new Frame();
        frame.setFrameType(FrameType.SET_FEE_STRATEGY_REQUEST);
        frame.setSequence((short) 1);

        byte[] body = feeResponseBuilder.buildCommand4getfee(req.getPileCode());
        frame.setBody(body);

        ch.writeAndFlush(Unpooled.wrappedBuffer(codec.encode(frame)));
        log.info("🚀 下发 计费命令命令: pileCode={}", req.getPileCode());
    }


    private static final String BMS_PARAM_KEY = "bms:param";
    public void saveBmsParamConfig(BmsParamConfig config) {
        String key = BMS_PARAM_KEY + ":" + config.getPileCode() + ":" + config.getGunNo();
        redis.setObject(key,config,30, TimeUnit.MINUTES);
        // 异步写库（可选）
        // pileBmsParamMapper.upsert(config);
    }

    public void saveBmsChargingInfo(BmsChargingInfo info) {

    }
}