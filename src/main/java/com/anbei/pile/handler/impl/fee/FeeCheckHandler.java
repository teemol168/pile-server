package com.anbei.pile.handler.impl.fee;

import cn.hutool.json.JSONUtil;
import com.anbei.pile.codec.DataConverter;
import com.anbei.pile.codec.FrameCodec;
import com.anbei.pile.constant.FrameType;
import com.anbei.pile.handler.FrameHandler;
import com.anbei.pile.model.Frame;
import com.anbei.pile.model.db.Pile;
import com.anbei.pile.service.FeeStrategyService;
import com.anbei.pile.service.PileService;
import io.netty.buffer.Unpooled;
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
public class FeeCheckHandler implements FrameHandler {
    @Autowired
    private FeeStrategyService feeStrategyService;
    @Autowired
    private DataConverter converter;
    @Autowired
    private FrameCodec codec;

    @Override
    public byte getFrameType() {
        return FrameType.FEE_CHECCK_REQUEST;
    }

    @Override
    public void handle(Frame frame, ChannelHandlerContext ctx) {
        byte[] body = frame.getBody();

        String pileCode = converter.toBcd(body, 0, 7);
        String feeModel = converter.toBcd(body, 7, 2);

        boolean ok = feeStrategyService.checkFeeModel(pileCode, feeModel);
        log.info("计费模型校验: pileCode={}, model={},result={} ", pileCode,feeModel,ok);

        Frame response = new Frame();
        response.setSequence(frame.getSequence());
        response.setFrameType(FrameType.FEE_CHECCK_RESPONSE);
        byte[] respBody = new byte[10];
        System.arraycopy(converter.fromBcd(pileCode, 7), 0, respBody, 0, 7);
        System.arraycopy(converter.fromBcd(feeModel, 2), 0, respBody, 7, 2);
        respBody[9] = ok? FrameType.RESULT_SUCCESS: FrameType.RESULT_FAILURE;
        response.setBody(respBody);

        ctx.writeAndFlush(Unpooled.wrappedBuffer(codec.encode(response)));  // sent immediately
    }
}