package com.yunlan.data.service;

import com.yunlan.common.exception.BusinessException;
import com.yunlan.common.util.MaskUtil;
import com.yunlan.data.entity.DataJobLog;
import com.yunlan.data.mapper.DataJobLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * DWS 日汇总重算服务。
 * 幂等策略：先删目标日期区间，再按依赖顺序 INSERT SELECT（漏斗依赖已重算的 DWS）。
 * Redis SETNX 分布式锁防并发重算；锁带所有权令牌并由看门狗续期。
 */
@Slf4j
@Service
public class SummaryJobService {

    private static final String LOCK_KEY = "yunlan:job:summary:lock";
    private static final Duration LOCK_TTL = Duration.ofMinutes(30);
    private static final long RENEW_INTERVAL_MINUTES = 10;
    private static final int MAX_RERUN_DAYS = 366;
    private static final DefaultRedisScript<Long> RENEW_SCRIPT = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then "
                    + "return redis.call('pexpire', KEYS[1], ARGV[2]) else return 0 end", Long.class);
    private static final DefaultRedisScript<Long> RELEASE_SCRIPT = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then "
                    + "return redis.call('del', KEYS[1]) else return 0 end", Long.class);
    private static final ScheduledExecutorService LOCK_WATCHDOG = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread thread = new Thread(r, "summary-lock-watchdog");
        thread.setDaemon(true);
        return thread;
    });

    private final SummaryRebuildTransactionService transactionService;
    private final DataJobLogMapper jobLogMapper;
    private final StringRedisTemplate redisTemplate;
    private final com.yunlan.common.cache.AnalysisCacheService cacheService;

    public SummaryJobService(SummaryRebuildTransactionService transactionService, DataJobLogMapper jobLogMapper,
                             StringRedisTemplate redisTemplate,
                             com.yunlan.common.cache.AnalysisCacheService cacheService) {
        this.transactionService = transactionService;
        this.jobLogMapper = jobLogMapper;
        this.redisTemplate = redisTemplate;
        this.cacheService = cacheService;
    }

    /**
     * 重算指定日期区间的全部 DWS 汇总。
     * @param triggerType 1定时，2手动，3导入触发
     */
    public DataJobLog rebuild(LocalDate start, LocalDate end, int triggerType, Long operatorId) {
        if (start == null || end == null || start.isAfter(end)) {
            throw new BusinessException("重跑日期区间不合法");
        }
        if (ChronoUnit.DAYS.between(start, end) >= MAX_RERUN_DAYS) {
            throw new BusinessException("单次重跑区间不能超过 " + MAX_RERUN_DAYS + " 天");
        }
        String lockToken = tryLock();
        if (lockToken == null) {
            throw new BusinessException("已有汇总任务在运行，请稍后再试");
        }
        ScheduledFuture<?> watchdog = startWatchdog(lockToken);

        DataJobLog jobLog = new DataJobLog();
        jobLog.setJobName("DWS日汇总重算 " + start + " ~ " + end);
        jobLog.setJobType("DWS_REBUILD");
        jobLog.setBusinessDate(start);
        jobLog.setTriggerType(triggerType);
        jobLog.setStartTime(LocalDateTime.now());
        jobLog.setStatus(0);
        jobLog.setOperatorId(operatorId);
        try {
            jobLogMapper.insert(jobLog);
            int rows = transactionService.rebuild(start, end);
            jobLog.setStatus(1);
            jobLog.setSuccessCount(rows);
            // 汇总数据已变更，清理全部分析缓存，看板立即反映新数据
            cacheService.evictAll();
            log.info("DWS 汇总重算完成 {}~{}，写入 {} 行", start, end, rows);
        } catch (Exception e) {
            jobLog.setStatus(2);
            jobLog.setErrorMessage(MaskUtil.maskSensitive(e.getMessage()));
            log.error("DWS 汇总重算失败 {}~{}: {}", start, end,
                    MaskUtil.maskSensitive(e.getMessage()));
            throw e;
        } finally {
            try {
                if (jobLog.getId() != null) {
                    jobLog.setEndTime(LocalDateTime.now());
                    jobLogMapper.updateById(jobLog);
                }
            } finally {
                watchdog.cancel(false);
                unlock(lockToken);
            }
        }
        return jobLog;
    }

    private String tryLock() {
        String token = UUID.randomUUID().toString();
        try {
            return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(LOCK_KEY, token, LOCK_TTL))
                    ? token : null;
        } catch (Exception e) {
            log.error("Redis 汇总锁不可用，拒绝执行重算，避免多实例并发破坏数据", e);
            throw new BusinessException("汇总锁服务不可用，请稍后重试");
        }
    }

    private ScheduledFuture<?> startWatchdog(String token) {
        return LOCK_WATCHDOG.scheduleAtFixedRate(() -> renew(token),
                RENEW_INTERVAL_MINUTES, RENEW_INTERVAL_MINUTES, TimeUnit.MINUTES);
    }

    private void renew(String token) {
        try {
            Long renewed = redisTemplate.execute(RENEW_SCRIPT, Collections.singletonList(LOCK_KEY),
                    token, String.valueOf(LOCK_TTL.toMillis()));
            if (!Long.valueOf(1L).equals(renewed)) {
                log.error("汇总锁续期失败：当前任务已失去锁所有权");
            }
        } catch (Exception e) {
            log.error("汇总锁续期异常", e);
        }
    }

    private void unlock(String token) {
        try {
            redisTemplate.execute(RELEASE_SCRIPT, Collections.singletonList(LOCK_KEY), token);
        } catch (Exception e) {
            log.warn("汇总锁释放失败，将等待 TTL 自动过期: {}", e.getMessage());
        }
    }
}
