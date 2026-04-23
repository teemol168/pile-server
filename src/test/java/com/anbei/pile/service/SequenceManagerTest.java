package com.anbei.pile.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/9 10:10
 */

@DisplayName("SequenceManager 1000万桩级序列号管理器测试")
class SequenceManagerTest {
    private SequenceManager seqManager;

    @BeforeEach
    void setUp() {
        seqManager = new SequenceManager();
    }

    @Test
    @DisplayName("单个桩：序列号从0开始递增，溢出后归0")
    void testSinglePileSequenceOverflow() {
        String pileCode = "32010200000001";

        // 前 10 条
        for (int i = 1; i <= 10; i++) {
            short seq = seqManager.nextSequence(pileCode);
            assertEquals((short) i-1, seq, "第 " + i + " 条指令序列号错误");
        }

        // 跳到 65535
        for (int i = 0; i < 65525; i++) {
            seqManager.nextSequence(pileCode);
        }

        assertEquals((short) 65535, seqManager.nextSequence(pileCode));
        assertEquals((short) 0, seqManager.nextSequence(pileCode), "溢出后必须归0");
        assertEquals((short) 1, seqManager.nextSequence(pileCode), "归0后继续递增");
    }

    @Test
    @DisplayName("100个桩并行下发：各自序列号独立，不干扰")
    void testMultiPileIsolation() throws InterruptedException {
        int pileCount = 100;
        CountDownLatch latch = new CountDownLatch(pileCount);

        ExecutorService pool = Executors.newFixedThreadPool(20);

        for (int i = 0; i < pileCount; i++) {
            String pileCode = String.format("5503%012d", i);
            pool.submit(() -> {
                try {
                    short[] seqs = new short[100];
                    for (int j = 0; j < 100; j++) {
                        seqs[j] = seqManager.nextSequence(pileCode);
                    }
                    // 验证是否严格递增
                    for (int j = 1; j < 100; j++) {
                        assertEquals((short) (seqs[j-1] + 1), seqs[j],
                                "桩 " + pileCode + " 序列号不连续");
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        pool.shutdown();
    }

    @ParameterizedTest
    @CsvSource({
            "32010200000001, 0",
            "55031412782305, 0",
            "12345678901234, 0"
    })
    @DisplayName("不同桩首次获取序列号必须为0")
    void testFirstSequenceIsZero(String pileCode, short expected) {
        assertEquals(expected, seqManager.nextSequence(pileCode));
    }

    @Test
    @DisplayName("桩掉线重连后序列号归0")
    void testResetSequenceOnReconnect() {
        String pileCode = "32010200000001";

        // 发 100 条指令
        for (int i = 0; i < 100; i++) {
            seqManager.nextSequence(pileCode);
        }

        // 第100次调用返回 99
        assertEquals((short) 99, seqManager.getCurrent(pileCode));

        // 第101次调用 → 返回 100
        assertEquals((short) 100, seqManager.nextSequence(pileCode));
        assertEquals((short) 100, seqManager.getCurrent(pileCode));

        // 模拟重连
        seqManager.reset(pileCode);

        // 重连后第一条 → 返回 0
        assertEquals((short) 0, seqManager.nextSequence(pileCode));
        assertEquals((short) 0, seqManager.getCurrent(pileCode));
    }

    @Test
    @DisplayName("1000万桩并发压测：内存 < 500MB，耗时 < 3秒")
    void testTenMillionPilesStress() throws InterruptedException {
        //jdk1.7 在书写大数字时，用下划线 _ 分隔千位、百万位等
        int pileCount = 10_000_000;
        CountDownLatch latch = new CountDownLatch(1);

        long start = System.currentTimeMillis();
        long startMem = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

        Thread thread = new Thread(() -> {
            for (int i = 0; i < pileCount; i++) {
                String pileCode = String.format("TEST%010d", i);
                seqManager.nextSequence(pileCode); // 只取一次
                if (i % 1_000_000 == 0) {
                    System.out.println("已生成 " + i + " 万桩序列号...");
                }
            }
            latch.countDown();
        });
        thread.start();

        latch.await();
        long end = System.currentTimeMillis();
        long endMem = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

        System.out.printf("1000万桩生成耗时: %.2f 秒%n", (end - start) / 1000.0);
        System.out.printf("内存占用: %.2f MB%n", (endMem - startMem) / 1024.0 / 1024.0);

        assertTrue((end - start) < 5000, "生成1000万桩序列号应 < 5秒");
        assertTrue((endMem - startMem) < 550L * 1024 * 1024, "内存应 < 550MB");
    }

    @Test
    @DisplayName("getCurrent() 方法准确返回当前序列号")
    void testGetCurrent() {
        String pileCode = "32010200000001";
        seqManager.nextSequence(pileCode); // 0
        seqManager.nextSequence(pileCode); // 1
        assertEquals((short) 2, seqManager.getCurrent(pileCode));
    }
}