package com.anbei.pile.handler.impl.mantenance;

import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.FrameHandler;
import com.anbei.pile.model.Frame;
import com.anbei.pile.service.ChargeService;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/10/21 21:11
 */
@Slf4j
@Component
public class SetParamResponseFrameHandler implements FrameHandler {
    @Autowired
    private ChargeService chargeService;
    @Autowired
    private DataConverter converter;

    @Override
    public byte getFrameType() {
        return FrameType.SET_PILE_PARAM_RESPONSE;
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] body = frame.getBody();
        if (body == null || body.length < 8) {
            log.warn("充电停止帧数据长度不足");
            return;
        }
        int offset = 0;
        // 1. 桩编号 BCD 7字节
        String pileCode = converter.toBcd(body, offset, 7).trim();
        offset += 7;

        // 2. 执行结果
        int result = body[offset] & 0xFF; // BCD 低4位

        log.info("设置充电桩功工作参数应答: pileCode={}, result={}",pileCode, result == 1 ? "成功" : "失败");

        // TODO: 业务处理L
        // if (result == 1) { 设置成功，更新订单状态 }
        // else { 设置失败，记录原因，通知用户 }
    }

}