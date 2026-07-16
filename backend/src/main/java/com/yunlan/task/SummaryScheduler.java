package com.yunlan.task;

import com.yunlan.data.service.SummaryJobService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 定时任务：每日 01:00 重算 T-1（含 T 当天，覆盖跨天导入的数据）
 */
@Slf4j
@Component
public class SummaryScheduler {

    private final SummaryJobService summaryJobService;

    public SummaryScheduler(SummaryJobService summaryJobService) {
        this.summaryJobService = summaryJobService;
    }

    @Scheduled(cron = "0 0 1 * * ?")
    public void dailySummary() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        try {
            summaryJobService.rebuild(yesterday, LocalDate.now(), 1, null);
        } catch (Exception e) {
            log.error("每日汇总任务失败", e);
        }
    }
}
