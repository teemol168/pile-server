package com.anbei.pile.handler.impl.fee;

import cn.hutool.json.JSONUtil;
import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.codec.FeeUtil;
import com.anbei.pile.codec.FrameCodec;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.FrameHandler;
import com.anbei.pile.model.Frame;
import com.anbei.pile.model.db.FeeStrategy;
import com.anbei.pile.service.FeeStrategyService;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;

import static com.anbei.pile.codec.FeeUtil.*;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/10/21 21:11
 */

@Slf4j
@Component
public class FeeRequestHandler implements FrameHandler {
    @Autowired
    private FeeStrategyService feeStrategyService;
    @Autowired
    private DataConverter converter;
    @Autowired
    private FrameCodec codec;
    @Autowired
    private FeeResponseBuilder feeResponseBuilder;

    @Override
    public byte getFrameType() {
        return FrameType.FEE_REQUEST_REQUEST;
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] srcBody = frame.getBody();
        String pileCode = converter.toBcd(srcBody, 0, 7);

        byte[] body  = feeResponseBuilder.buildCommand4getfee(pileCode);

        // 组装响应
        Frame response = new Frame();
        response.setSequence(frame.getSequence());
        response.setFrameType(FrameType.FEE_REQUEST_RESPONSE);
        response.setBody(body);

        ctx.writeAndFlush(Unpooled.wrappedBuffer(codec.encode(response)));
    }


}