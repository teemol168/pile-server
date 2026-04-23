package com.anbei.pile.service;

import cn.hutool.json.JSONUtil;
import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.codec.FrameCodec;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.ChannelManager;
import com.anbei.pile.mapper.PileGunRealtimeMapper;
import com.anbei.pile.model.Frame;
import com.anbei.pile.model.PileBase;
import com.anbei.pile.model.realtime.ChargeEndData;
import com.anbei.pile.model.realtime.ChargeErrorData;
import com.anbei.pile.model.realtime.HandshakeData;
import com.anbei.pile.model.realtime.PileGunRealtime;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author shuzhong
 * @Description 实时数据
 * @createTime 2025/10/21 21:03
 */

@Slf4j
@Service
public class RealTimeService  extends ServiceImpl<PileGunRealtimeMapper, PileGunRealtime> {
    @Autowired
    private ChannelManager channelManager;
    @Autowired
    private DataConverter converter;
    @Autowired
    private FrameCodec codec;

    @Autowired
    private RedisService redis;


    private static final String REALTIME_CACHE_KEY = "pile:realtime:cache";

    public void sendRealTimeCommand(PileBase req) {
        Channel ch = channelManager.getChannel(req.getPileCode());
        if (ch == null || !ch.isActive()) {
            throw new RuntimeException("充电桩不在线: " + req.getPileCode());
        }

        Frame frame = new Frame();
        frame.setFrameType(FrameType.REALTIME_DATA_REQUEST);
        frame.setSequence((short) 1);

        byte[] body = buildRealTimeCommandBody(req);
        frame.setBody(body);

        ch.writeAndFlush(Unpooled.wrappedBuffer(codec.encode(frame)));
        log.info("🚀 下发停机充电命令: pileCode={}, gunNo={}", req.getPileCode(), req.getGunNo());
    }

    public byte[] buildRealTimeCommandBody(PileBase request) {
        byte[] body = new byte[8];
        int offset = 0;

        System.arraycopy(converter.fromBcd(request.getPileCode(), 7), 0, body, offset, 7);
        offset += 7;
        // 枪号（1字节BCD）
        System.arraycopy(converter.fromBcd(request.getGunNo(), 1), 0, body, offset, 1);

        return body;
    }

    public void saveRealtimeData(PileGunRealtime data) {
        log.info("保存实时数据: {}", JSONUtil.toJsonStr(data));
    }

    // 变位上送：与上一次数据对比，变化字段触发告警或推送
    public void checkAndPushChange(PileGunRealtime data) {
        String key = "pile:last:" + data.getPileCode() + ":" + data.getGunNo();
        PileGunRealtime last = redis.getObject(key, PileGunRealtime.class);

        if (last == null || isChanged(last, data)) {
            // 变位了！立刻写库！
            this.getBaseMapper().upsertRealtime(data);

            // 更新缓存
            redis.setObject(key, data, 7, TimeUnit.DAYS);

            // 推大屏
//            webSocketPushService.push(data);

            log.warn("变位写库 → 桩:{} 枪:{} {}V {}A {}→{}",
                    data.getPileCode(), data.getGunNo(),
                    data.getVoltage(), data.getCurrent(),
                    last == null ? "首次" : last.getStatus(),
                    data.getGunReturned());
        }
    }

    private boolean isChanged(PileGunRealtime old, PileGunRealtime now) {
        return !Objects.equals(old.getStatus(), now.getStatus()) ||
                old.getGunConnected() != now.getGunConnected() ||
                old.getGunReturned() != now.getGunReturned()||
                !Objects.equals(old.getSoc(), now.getSoc()) ||
                Math.abs(old.getVoltage() - now.getVoltage()) > 0.1 ||
                Math.abs(old.getCurrent() - now.getCurrent()) > 0.1;
    }

    public void saveHandshakeData(HandshakeData data) {
        log.info("保存握手数据: {}", JSONUtil.toJsonStr(data));
    }

    public void finishCharge(ChargeEndData data) {
        log.info("结束充电: {}", JSONUtil.toJsonStr(data));
    }

    /**
     * 收到充电桩和BMS错误帧，
     * @param data
     */
    public void saveErrorLog(ChargeErrorData data) {
        log.info("保存错误日志: {}", JSONUtil.toJsonStr(data));
    }
    public void forceStopCharge(ChargeErrorData data) {
        log.info("强制结束充电: {}", JSONUtil.toJsonStr(data));
    }


}