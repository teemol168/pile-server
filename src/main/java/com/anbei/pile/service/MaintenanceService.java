package com.anbei.pile.service;

import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.codec.FrameCodec;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.ChannelManager;
import com.anbei.pile.model.Frame;
import com.anbei.pile.model.maintenance.QrCodeConfigCommand;
import com.anbei.pile.model.maintenance.RemoteUpgradeCommand;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author shuzhong
 * @Description 实时数据
 * @createTime 2025/11/04 22:35
 */

@Slf4j
@Service
public class MaintenanceService {
    @Autowired
    private ChannelManager channelManager;
    @Autowired
    private DataConverter converter;
    @Autowired
    private FrameCodec codec;
    @Autowired
    private SequenceManager sequenceManager;

    /**
     * 充电桩重启
     * @param pileCode
     * @param value
     */
    public void restart(String pileCode, int value) {
        Channel ch = channelManager.getChannel(pileCode);
        if (ch == null || !ch.isActive()) {
            throw new RuntimeException("充电桩不在线: " + pileCode);
        }

        byte[] respBody = new byte[8];
        System.arraycopy(converter.fromBcd(pileCode, 7), 0, respBody, 0, 7);
        respBody[7] = (byte) value;

        Frame frame = Frame.builder()
                .frameType(FrameType.RESTART_REQUEST)
                .sequence(sequenceManager.nextSequence(pileCode))
                .body(respBody)
                .build();

        ch.writeAndFlush(Unpooled.wrappedBuffer(codec.encode(frame)));
        log.info("🚀 下发重启命令: pileCode={}, value={}",pileCode, value);
    }

    /**
     * 9.1 充电桩工作参数设置（0x52）
     * @param pileCode 桩编号
     * @param enable   0x00=允许工作，0x01=停止使用（锁桩）
     * @param maxPower 30~100（表示 30%~100% 功率）
     */
    public void setPileWorkParam(String pileCode, int enable, int maxPower) {
        Channel ch = channelManager.getChannel(pileCode);
        if (ch == null || !ch.isActive()) {
            throw new RuntimeException("充电桩不在线: " + pileCode);
        }

        byte[] respBody = new byte[9];
        System.arraycopy(converter.fromBcd(pileCode, 7), 0, respBody, 0, 7);
        respBody[7] =  (byte) (enable & 0xFF); ;
        respBody[8] = (byte) (maxPower & 0xFF) ;

        Frame frame = Frame.builder()
                .frameType(FrameType.SET_PILE_PARAM_REQUEST)
                .sequence(sequenceManager.nextSequence(pileCode))
                .body(respBody)
                .build();

        ch.writeAndFlush(Unpooled.wrappedBuffer(codec.encode(frame)));
        log.info("🚀 下发重启命令: pileCode={}, enable={},maxOutput",pileCode, enable,maxPower);
    }

    /**
     * 11.3 远程升级（0x94）
     * @param cmd
     */
    public void remoteUpgrade(RemoteUpgradeCommand cmd) {
        Channel ch = channelManager.getChannel(cmd.getPileCode());
        if (ch == null || !ch.isActive()) {
            throw new RuntimeException("充电桩不在线: " + cmd.getPileCode());
        }

        byte[] body = new byte[94];
        int offset = 0;

        // 1. 桩编号 → 用你的神器！
        System.arraycopy(converter.fromBcd(cmd.getPileCode(), 7), 0, body, offset, 7);
        offset += 7;

        // 2. 桩型号
        body[offset++] = (byte) (cmd.getPileType() & 0xFF);

        // 3. 桩功率 → 小端 2 字节
        System.arraycopy(converter.fromBin(cmd.getPilePower(), 2, 1.0), 0, body, offset, 2);
        offset += 2;

        // 4. 升级服务器地址 → 用你的 ASCII 神器！
        System.arraycopy(converter.fromAscii(cmd.getServerIp(), 16), 0, body, offset, 16);
        offset += 16;

        // 5. 端口 → 小端 2 字节
        System.arraycopy(converter.fromBin(cmd.getServerPort(), 2, 1.0), 0, body, offset, 2);
        offset += 2;

        // 6. 用户名
        System.arraycopy(converter.fromAscii(cmd.getUsername(), 16), 0, body, offset, 16);
        offset += 16;

        // 7. 密码
        System.arraycopy(converter.fromAscii(cmd.getPassword(), 16), 0, body, offset, 16);
        offset += 16;

        // 8. 文件路径
        System.arraycopy(converter.fromAscii(cmd.getFilePath(), 32), 0, body, offset, 32);
        offset += 32;

        // 9. 执行控制
        body[offset++] = (byte) (cmd.getExecMode() & 0xFF);

        // 10. 下载超时时间
        body[offset++] = (byte) (cmd.getTimeoutMinutes() & 0xFF);

        Frame frame = Frame.builder()
                .frameType(FrameType.UPGRADE_REQUEST)
                .sequence(sequenceManager.nextSequence(cmd.getPileCode()))
                .body(body)
                .build();

        ch.writeAndFlush(Unpooled.wrappedBuffer(codec.encode(frame)));

        log.warn("远程升级 → 桩:{} {}kW {} → {}:{}@{}:{} [{}min]",
                cmd.getPileCode(), cmd.getPilePower(),
                cmd.getPileType() == 1 ? "直流" : "交流",
                cmd.getFilePath(), cmd.getUsername(), cmd.getServerIp(), cmd.getServerPort(),
                cmd.getTimeoutMinutes());
    }

    /**
     * 9.3 对时设置 (0x56) - 每天自动发送
     */
    public void syncTime(String pileCode, LocalDateTime time) {
        Channel ch = channelManager.getChannel(pileCode);
        if (ch == null || !ch.isActive()) {
            log.warn("对时失败：桩不在线 {}", pileCode);
            return;
        }

        byte[] body = new byte[14]; // 7 + 7
        int offset = 0;

        // 1. 桩编号 BCD 7字节
        System.arraycopy(converter.fromBcd(pileCode, 7), 0, body, offset, 7);
        offset += 7;

        // 2. 当前时间 CP56Time2a 7字节
        System.arraycopy(converter.fromCp56Time2a(time), 0, body, offset, 7);

        Frame frame = Frame.builder()
                .frameType(FrameType.TIME_SYNC_REQUEST)
                .sequence(sequenceManager.nextSequence(pileCode))
                .body(body)
                .build();

        ch.writeAndFlush(Unpooled.wrappedBuffer(codec.encode(frame)));

        log.warn("对时指令下发 → 桩:{} 时间: {}", pileCode, time.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }


    // 内存缓存：pileCode -> config（断电不存）
    private final ConcurrentHashMap<String, QrCodeConfigCommand> qrCodeCache = new ConcurrentHashMap<>();
    /**
     * 下发二维码前缀（0xF0），有问题：
     * 1.下发命令没有枪号，但启动需要，不下发怎么直到二维码和抢号的关系
     * 2.何时下发：注册通过后下发，但还是没枪号和二维码的关系
     * @param cmd 命令
     */
    public void sendQrCodePrefix(QrCodeConfigCommand cmd) {
        Channel ch = channelManager.getChannel(cmd.getPileCode());
        if (ch == null || !ch.isActive()) {
            throw new RuntimeException("充电桩不在线: " + cmd.getPileCode());
        }

        byte[] prefixBytes = cmd.getPrefix().getBytes(StandardCharsets.US_ASCII);
        int prefixLen = Math.min(prefixBytes.length, 200); // 协议最大200

        byte[] body = new byte[9 + prefixLen];
        int offset = 0;

        // 1. 桩编码 BCD 7字节
        System.arraycopy(converter.fromBcd(cmd.getPileCode(), 7), 0, body, offset, 7);
        offset += 7;

        // 2. 二维码格式 BIN 1字节
        body[offset++] = (byte) (cmd.getFormat() & 0xFF);

        // 3. 前缀长度 BIN 1字节
        body[offset++] = (byte) prefixLen;

        // 4. 前缀 ASCII
        System.arraycopy(prefixBytes, 0, body, offset, prefixLen);

        Frame frame = Frame.builder()
                .frameType(FrameType.SET_QR_CODE_REQUEST)
                .sequence(sequenceManager.nextSequence(cmd.getPileCode()))
                .body(body)
                .build();

        ch.writeAndFlush(Unpooled.wrappedBuffer(codec.encode(frame)));

        log.info("下发二维码前缀 → 桩:{} 格式:{} 前缀:\"{}\" ({}字节)",
                cmd.getPileCode(), cmd.getFormat(), cmd.getPrefix(), prefixLen);
    }

    /**
     * 缓存二维码配置（注册前下发）
     * @param cmd 命令
     */
    public void cacheQrCodeConfig(QrCodeConfigCommand cmd) {
        qrCodeCache.put(cmd.getPileCode(), cmd);
        log.info("缓存二维码配置 → 桩:{} 待注册下发", cmd.getPileCode());
    }

    /**
     * 注册成功后触发下发
     * @param pileCode 桩编号
     */
    public void onPileRegistered(String pileCode) {
        QrCodeConfigCommand cmd = qrCodeCache.remove(pileCode);
        if (cmd != null) {
            try {
                sendQrCodePrefix(cmd);
            } catch (Exception e) {
                log.error("注册后下发二维码失败: 桩={}", pileCode, e);
            }
        }
    }
}