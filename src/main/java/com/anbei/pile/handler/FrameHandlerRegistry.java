package com.anbei.pile.handler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/10/21 21:11
 */
@Component
public class FrameHandlerRegistry {
    private Map<Byte, FrameHandler> handlers = new HashMap<>();

    @Autowired
    private List<FrameHandler> handlerList;

    @PostConstruct
    public void init() {
        for (FrameHandler handler : handlerList) {
            handlers.put(handler.getFrameType(), handler);
        }
    }

    public FrameHandler getHandler(byte frameType) {
        return handlers.get(frameType);
    }
}