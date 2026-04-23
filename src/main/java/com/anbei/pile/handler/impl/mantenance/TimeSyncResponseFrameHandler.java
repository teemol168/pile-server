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
 * @createTime 2025/11/9 14:10
 */
@Slf4j
@Component
public class TimeSyncResponseFrameHandler implements FrameHandler {

    @Autowired
    private DataConverter converter;

    @Override
    public byte getFrameType() {
        return FrameType.TIME_SYNC_RESPONSE;
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] body = frame.getBody();
        if (body == null || body.length < 14) {
            log.warn("对时应答数据长度不足");
            return;
        }

        String pileCode = converter.toBcd(body, 0, 7).trim();
        String timeStr = converter.toCp56Time2aString(body, 7);

        log.warn("对时应答成功 → 桩:{} 桩内时间: {}", pileCode, timeStr);

        // TODO: 更新数据库桩最后对时时间
        // pileService.updateLastSyncTime(pileCode, LocalDateTime.parse(timeStr, formatter));
    }
}