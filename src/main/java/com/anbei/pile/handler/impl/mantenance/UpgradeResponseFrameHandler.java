package com.anbei.pile.handler.impl.mantenance;

import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.FrameHandler;
import com.anbei.pile.model.Frame;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/9 13:37
 */
@Slf4j
@Component
public class UpgradeResponseFrameHandler implements FrameHandler {

    @Autowired
    private DataConverter converter;

    @Override
    public byte getFrameType() {
        return FrameType.UPGRADE_RESPONSE;
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] body = frame.getBody();
        if (body == null || body.length < 8) {
            log.warn("远程升级应答数据长度不足");
            return;
        }

        String pileCode = converter.toBcd(body, 0, 7).trim();
        int status = body[7] & 0xFF;

        String result;
        switch (status) {
            case 0x00:
                result = "升级成功";
                break;
            case 0x01:
                result = "桩编号错误";
                break;
            case 0x02:
                result = "程序与桩型号不符";
                break;
            case 0x03:
                result = "下载更新文件超时";
                break;
            default:
                result = "未知状态: 0x" + Integer.toHexString(status).toUpperCase();
                break;
        }

        log.warn("远程升级应答 → 桩:{} {}", pileCode, result);

        // 业务处理（你可以在这里推前端、写数据库）
        handleUpgradeResult(pileCode, status);
    }

    /**
     * 升级结果业务处理
     */
    private void handleUpgradeResult(String pileCode, int status) {
        // TODO:
        // 1. 更新数据库桩状态
        // 2. 推送到 WebSocket 前端
        // 3. 发钉钉/企业微信告警
        // 4. 触发回滚机制
        log.info("可在此处扩展升级后续逻辑，桩: {}，状态码: 0x{}", pileCode, Integer.toHexString(status));
    }
}