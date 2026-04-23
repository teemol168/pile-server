package com.anbei.pile.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/9 10:05
 */
@Service
public class SequenceManager {

    // 每个桩一个独立的序列号生成器
    private final ConcurrentMap<String, AtomicInteger> pileSeqMap = new ConcurrentHashMap<>();

    /**
     * 获取下一个序列号（从 0 开始）
     * 第一次调用返回 0
     */
    public short nextSequence(String pileCode) {
        AtomicInteger counter = pileSeqMap.computeIfAbsent(pileCode, k -> new AtomicInteger(-1));
        int next = counter.incrementAndGet(); // -1 → 0 → 1 → 2...

        if (next > 0xFFFF) {
            counter.compareAndSet(next, 0);
            next = 0;
        }
        return (short) next;
    }

    /**
     * 获取当前已发送的最后一条指令的序列号
     * 如果还没发过，返回 -1（表示未初始化）
     */
    public short getCurrent(String pileCode) {
        AtomicInteger counter = pileSeqMap.get(pileCode);
        if (counter == null) {
            return -1; // 还没发过任何指令
        }
        int value = counter.get();
        return (short) (value); // 因为 incrementAndGet 已经加1了
    }

    public void reset(String pileCode) {
        pileSeqMap.remove(pileCode);
    }
}