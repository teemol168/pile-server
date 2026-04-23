package com.anbei.pile.job;

import com.anbei.pile.handler.ChannelManager;
import com.anbei.pile.service.MaintenanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/9 17:15
 */
@Slf4j
@Component
public class TimeSyncTask {

    @Autowired
    private MaintenanceService maintenanceService;
    @Autowired private ChannelManager channelManager;

    @Scheduled(cron = "0 0 2 * * ?")
    public void syncAllPiles() {
        LocalDateTime now = LocalDateTime.now();
        channelManager.getAllChannels().forEach((pileCode, ch) -> {
            if (ch.isActive()) {
                maintenanceService.syncTime(pileCode, now);
            }
        });
        log.info("全网对时完成，时间: {}", now);
    }
}
