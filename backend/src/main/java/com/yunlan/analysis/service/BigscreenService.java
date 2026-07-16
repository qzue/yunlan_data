package com.yunlan.analysis.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yunlan.analysis.engine.AnalysisEngine;
import com.yunlan.analysis.engine.StatTable;
import com.yunlan.analysis.mapper.BigscreenMapper;
import com.yunlan.analysis.mapper.DashboardMapper;
import com.yunlan.analysis.mapper.RealtimeMapper;
import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.common.datapermission.DataPermissionCondition;
import com.yunlan.common.datapermission.DataPermissionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 大屏数据服务：一次请求返回全部模块的 JSON 快照。
 * 快照存 ads_bigscreen_summary，超过 60 秒自动重刷（大屏无个人视角，统一全量口径）。
 */
@Slf4j
@Service
public class BigscreenService {

    private static final long STALE_SECONDS = 60;
    private static final Set<String> REQUIRED_MODULES = Set.of(
            "core_metrics", "sales_trend", "channel_top", "product_top", "user_top", "funnel", "region_map");

    private final BigscreenMapper bigscreenMapper;
    private final AnalysisEngine engine;
    private final DashboardMapper dashboardMapper;
    private final RealtimeMapper realtimeMapper;
    private final ObjectMapper objectMapper;
    private final DataPermissionService dataPermissionService;

    public BigscreenService(BigscreenMapper bigscreenMapper, AnalysisEngine engine,
                            DashboardMapper dashboardMapper, RealtimeMapper realtimeMapper,
                            ObjectMapper objectMapper, DataPermissionService dataPermissionService) {
        this.bigscreenMapper = bigscreenMapper;
        this.engine = engine;
        this.dashboardMapper = dashboardMapper;
        this.realtimeMapper = realtimeMapper;
        this.objectMapper = objectMapper;
        this.dataPermissionService = dataPermissionService;
    }

    public Map<String, Object> summary() {
        DataPermissionCondition permission = dataPermissionService.build(null, null);
        if (!Boolean.TRUE.equals(permission.getAllData())) {
            return buildSummary(permission);
        }
        List<Map<String, Object>> snapshots = bigscreenMapper.selectToday();
        if (snapshots.isEmpty() || isStale(snapshots)) {
            refresh();
            snapshots = bigscreenMapper.selectToday();
        }
        Map<String, Object> result = new LinkedHashMap<>();
        for (Map<String, Object> row : snapshots) {
            try {
                result.put(String.valueOf(row.get("moduleCode")),
                        objectMapper.readValue(String.valueOf(row.get("payload")), Object.class));
            } catch (Exception e) {
                log.warn("大屏快照解析失败: {}", row.get("moduleCode"));
            }
        }
        return result;
    }

    private boolean isStale(List<Map<String, Object>> snapshots) {
        Set<String> present = new java.util.HashSet<>();
        for (Map<String, Object> row : snapshots) {
            present.add(String.valueOf(row.get("moduleCode")));
            Object time = row.get("refreshTime");
            if (!(time instanceof LocalDateTime dt)
                    || ChronoUnit.SECONDS.between(dt, LocalDateTime.now()) >= STALE_SECONDS) {
                return true;
            }
        }
        return !present.containsAll(REQUIRED_MODULES);
    }

    /** 重建全部模块快照（近 30 天 + 今日实时） */
    public synchronized void refresh() {
        Map<String, Object> modules = buildSummary(DataPermissionCondition.all(0L));
        for (Map.Entry<String, Object> module : modules.entrySet()) {
            save(module.getKey(), module.getValue());
        }
    }

    private Map<String, Object> buildSummary(DataPermissionCondition permission) {
        AnalysisQuery q = new AnalysisQuery();
        q.setStartDate(LocalDate.now().minusDays(29));
        q.setEndDate(LocalDate.now());
        q.normalize();

        // 核心指标：近 30 天汇总 + 今日实时
        Map<String, Object> core = new HashMap<>();
        core.put("period", engine.summary(StatTable.SALES_DAILY,
                "IFNULL(SUM(sales_amount),0) AS salesAmount, IFNULL(SUM(actual_amount),0) AS actualAmount, "
                + "IFNULL(SUM(refund_amount),0) AS refundAmount, IFNULL(SUM(order_count),0) AS orderCount, "
                + "IFNULL(SUM(paid_order_count),0) AS paidOrderCount", q, permission));
        Map<String, Object> today = new HashMap<>(realtimeMapper.selectTodaySummary(permission));
        today.putAll(realtimeMapper.selectTodayLeadCustomer(permission));
        core.put("today", today);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("core_metrics", core);
        result.put("sales_trend", engine.trend(StatTable.SALES_DAILY, "IFNULL(SUM(sales_amount),0)", q, permission));
        result.put("channel_top", engine.groupAgg(StatTable.CHANNEL_DAILY, "MAX(channel_name)", "channel_id",
                "IFNULL(SUM(sales_amount),0)", "IFNULL(SUM(paid_order_count),0)", "channel_id > 0", 8, q, permission));
        result.put("product_top", engine.groupAgg(StatTable.PRODUCT_DAILY, "MAX(product_name)", "product_id",
                "IFNULL(SUM(sales_amount),0)", "IFNULL(SUM(order_count),0)", "product_id > 0", 8, q, permission));
        result.put("user_top", engine.groupAgg(StatTable.TEAM_DAILY, "MAX(sales_user_name)", "sales_user_id",
                "IFNULL(SUM(sales_amount),0)", "IFNULL(SUM(paid_order_count),0)", "sales_user_id > 0", 8, q, permission));
        result.put("funnel", com.yunlan.analysis.controller.FunnelsController.buildStages(
                dashboardMapper.selectFunnelSummary(q, permission), true));
        result.put("region_map", engine.groupAgg(StatTable.REGION_DAILY, "province", "province",
                "IFNULL(SUM(sales_amount),0)", "IFNULL(SUM(order_count),0)", "province <> ''", 34, q, permission));
        return result;
    }

    private void save(String moduleCode, Object payload) {
        try {
            bigscreenMapper.upsert(moduleCode, objectMapper.writeValueAsString(payload));
        } catch (Exception e) {
            log.error("大屏模块快照写入失败: {}", moduleCode, e);
        }
    }
}
