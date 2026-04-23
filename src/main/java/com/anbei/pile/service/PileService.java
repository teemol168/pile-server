package com.anbei.pile.service;

import cn.hutool.json.JSONUtil;
import com.anbei.pile.handler.ChannelManager;
import com.anbei.pile.mapper.PileMapper;
import com.anbei.pile.model.db.Pile;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.netty.channel.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/10/21 21:02
 */

@Slf4j
@Service
public class PileService extends ServiceImpl<PileMapper, Pile> {

    @Autowired
    private ChannelManager channelManager;

    /**
     * 登录验证 + 注册通道（适用于单节点环境）
     *
     * @param pile    登录上报的桩信息
     * @param channel 当前Netty连接
     * @return 登录是否成功
     */
    public boolean handleLogin(Pile pile, Channel channel) {

        Pile dbPile = lambdaQuery().eq(Pile::getPileCode, pile.getPileCode()).one();

        if (dbPile == null) {
            log.warn("❌ 未注册的充电桩: {}", JSONUtil.toJsonStr(pile));
            return false;
        }
        if (dbPile.getGunCount() != pile.getGunCount()) {
            log.warn("❌ 充电桩枪数不匹配: {}", JSONUtil.toJsonStr(pile));
            return false;
        }

        lambdaUpdate()
                .eq(Pile::getPileCode, pile.getPileCode()) // 更新条件：匹配当前桩编码
                // 只更新传入pile中可能有值的字段，无值则不写（避免覆盖原有值）
                .set(pile.getType() != null, Pile::getType, pile.getType()) // 类型有值才更
                .set(pile.getGunCount() != null, Pile::getGunCount, pile.getGunCount()) // 枪数有值才更
                .set(pile.getProtocolVersion() != null, Pile::getProtocolVersion, pile.getProtocolVersion()) // 协议版本有值才更
                .set(pile.getSoftwareVersion() != null, Pile::getSoftwareVersion, pile.getSoftwareVersion()) // 软件版本有值才更
                .set(Pile::getStatus, "ONLINE") // 登录成功强制设为在线
                .set(Pile::getLastLogin, new Date()) // 强制更新最后登录时间
                .set(Pile::getLastHeartbeat, new Date()) // 强制更新最后心跳时间
                .update(); // 触发更新SQL（仅包含上述set的字段）
        // 4️⃣ 注册通道
        try {
            channelManager.register(pile.getPileCode(), channel);
            log.info("✅ 通道注册成功: pileCode={}, channelId={}", pile.getPileCode(), channel.id());
        } catch (Exception e) {
            log.error("❌ 通道注册异常: pileCode={}, error={}", pile.getPileCode(), e.getMessage(), e);
            return false;
        }
        log.info("✅ 登录成功，桩ID={}", pile);
        return true;
    }

    /**
     * 更新心跳，同时更新 枪号表
     */
    public void updateHeartbeat(String pileCode, Integer gunNo, String status) {
        lambdaUpdate()
                .eq(Pile::getPileCode, pileCode)
                .set(Pile::getLastHeartbeat, LocalDateTime.now())
                .set(Pile::getStatus, "ONLINE")
                .update();
        log.debug("❤️ 心跳更新: {}", pileCode);
    }

    /**
     * 掉线时更新状态
     */
    public void markOffline(String pileCode) {
        lambdaUpdate()
                .eq(Pile::getPileCode, pileCode)
                .set(Pile::getStatus, "OFFLINE")
                .update();
        log.info("❌ 掉线: {}", pileCode);
    }
}