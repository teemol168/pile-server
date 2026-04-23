package com.anbei.pile.handler;

import io.netty.channel.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author shuzhong
 * @Description 管理充电桩与Channel的对应关系
 * todo:改成分布式：redis保存pileId和Nodde的映射关系，支付完成后,通过dubbo直接发送到对应节点
 * @createTime 2025/11/3 14:52
 */
@Slf4j
@Component
public class ChannelManager {

    private final ConcurrentHashMap<String, Channel> channelMap = new ConcurrentHashMap<>();

    /**
     * 注册新通道（若已有连接则关闭旧通道）
     */
    public void register(String pileCode, Channel channel) {
        if (pileCode == null || channel == null) return;

        Channel old = channelMap.put(pileCode, channel);
        if (old != null && old != channel) {
            log.warn("⚠️ 桩 {} 已存在旧通道，关闭旧连接: {}", pileCode, old.id());
            old.close();
        }

        log.info("🔌 注册桩通道: pileCode={}, channel={}", pileCode, channel.id());
    }

    /**
     * 获取通道
     */
    public Channel getChannel(String pileCode) {
        return channelMap.get(pileCode);
    }

    /**
     * 获取所有通道（只读视图）
     *
     * @return Map<pileCode, Channel>
     */
    public Map<String, Channel> getAllChannels() {
        // 返回一个不可修改的只读视图，避免外部误改
        return Collections.unmodifiableMap(channelMap);
    }
    /**
     * 删除通道
     */
    public void unregister(String pileCode) {
        Channel channel = channelMap.remove(pileCode);
        if (channel != null) {
            log.info("🧹 通道已注销: pileCode={}, channelId={}", pileCode, channel.id());
        }
    }
}