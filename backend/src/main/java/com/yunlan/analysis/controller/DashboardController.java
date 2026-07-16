package com.yunlan.analysis.controller;

import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.analysis.service.DashboardService;
import com.yunlan.analysis.vo.DashboardSummaryVO;
import com.yunlan.analysis.vo.FunnelStageVO;
import com.yunlan.analysis.vo.RankItemVO;
import com.yunlan.analysis.vo.TrendPointVO;
import com.yunlan.common.result.Result;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/analysis/dashboard")
public class DashboardController {

    private static final Set<String> TREND_TYPES = Set.of("sales", "order", "lead", "customer");
    private static final Set<String> RANK_TYPES = Set.of("user", "dept", "channel", "product");

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @PreAuthorize("@permission.hasPermission('analysis:dashboard:view')")
    @GetMapping("/summary")
    public Result<DashboardSummaryVO> summary(AnalysisQuery query) {
        return Result.ok(dashboardService.summary(query));
    }

    @PreAuthorize("@permission.hasPermission('analysis:dashboard:view')")
    @GetMapping("/trend/{type}")
    public Result<List<TrendPointVO>> trend(@PathVariable String type, AnalysisQuery query) {
        if (!TREND_TYPES.contains(type)) {
            return Result.fail("不支持的趋势类型");
        }
        return Result.ok(dashboardService.trend(query, type));
    }

    @PreAuthorize("@permission.hasPermission('analysis:dashboard:view')")
    @GetMapping("/ranking/{rankBy}")
    public Result<List<RankItemVO>> ranking(@PathVariable String rankBy, AnalysisQuery query) {
        if (!RANK_TYPES.contains(rankBy)) {
            return Result.fail("不支持的排行类型");
        }
        return Result.ok(dashboardService.ranking(query, rankBy));
    }

    @PreAuthorize("@permission.hasPermission('analysis:dashboard:view')")
    @GetMapping("/funnel")
    public Result<List<FunnelStageVO>> funnel(AnalysisQuery query) {
        return Result.ok(dashboardService.funnel(query));
    }
}
