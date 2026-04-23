package com.anbei.pile.handler.impl;

import cn.hutool.json.JSONUtil;
import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.codec.FrameCodec;
import com.anbei.pile.constant.ChannelAttributeConstant;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.ChannelManager;
import com.anbei.pile.handler.FrameHandler;
import com.anbei.pile.model.Frame;
import com.anbei.pile.model.db.Pile;
import com.anbei.pile.service.PileService;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.AttributeKey;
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
public class LoginFrameHandler implements FrameHandler {
    @Autowired
    private PileService pileService;
    @Autowired
    private DataConverter converter;
    @Autowired
    private FrameCodec codec;

    @Override
    public byte getFrameType() {
        return FrameType.LOGIN_REQUEST;
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] body = frame.getBody();
        Channel channel = ctx.channel();

        Pile pile = new Pile();
        pile.setPileCode(converter.toBcd(body, 0, 7));
        pile.setType(body[7] & 0xFF);
        pile.setGunCount(body[8] & 0xFF);

        //按协议“字节值 = 版本号×10”规则解析
        int protocolVersionValue = body[9] & 0xFF; // 转为无符号整数（避免负数，协议中版本为正数）
        int major = protocolVersionValue / 10;      // 主版本（整除10）
        int minor = protocolVersionValue % 10;      // 次版本（取余10）
        pile.setProtocolVersion(String.format("V%d.%d", major, minor));
        pile.setSoftwareVersion(converter.toAscii(body, 10, 8));

        log.info("🔌 登录请求: pile={}", JSONUtil.toJsonStr(pile));

        ctx.channel().attr(ChannelAttributeConstant.PILE_CODE).set(pile.getPileCode());
        boolean ok = pileService.handleLogin(pile,channel);

        // 回复0x02
        Frame response = new Frame();
        response.setSequence(frame.getSequence());
        response.setFrameType(FrameType.LOGIN_RESPONSE);
        byte[] respBody = new byte[8];
        System.arraycopy(converter.fromBcd(pile.getPileCode(), 7), 0, respBody, 0, 7);
        respBody[7] = ok? FrameType.RESULT_SUCCESS: FrameType.RESULT_FAILURE;
        response.setBody(respBody);
//        ctx.write(codec.encode(response));

        ctx.writeAndFlush(Unpooled.wrappedBuffer(codec.encode(response)));  // sent immediately

        log.info("充电桩登录: pileId={},result={}", pile.getPileCode(),ok);
    }
}