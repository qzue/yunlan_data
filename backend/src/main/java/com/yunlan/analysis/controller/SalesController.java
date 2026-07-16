package com.yunlan.analysis.controller;

import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.analysis.service.SalesService;
import com.yunlan.analysis.vo.RankItemVO;
import com.yunlan.analysis.vo.SalesDetailVO;
import com.yunlan.analysis.vo.TrendPointVO;
import com.yunlan.common.log.OperationLog;
import com.yunlan.common.result.PageResult;
import com.yunlan.common.result.Result;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analysis/sales")
public class SalesController {

    private final SalesService salesService;

    public SalesController(SalesService salesService) {
        this.salesService = salesService;
    }

    @PreAuthorize("@permission.hasPermission('analysis:sales:view')")
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary(AnalysisQuery query) {
        return Result.ok(salesService.summary(query));
    }

    @PreAuthorize("@permission.hasPermission('analysis:sales:view')")
    @GetMapping("/trend")
    public Result<List<TrendPointVO>> trend(AnalysisQuery query) {
        return Result.ok(salesService.trend(query));
    }

    @PreAuthorize("@permission.hasPermission('analysis:sales:view')")
    @GetMapping("/user-ranking")
    public Result<List<RankItemVO>> userRanking(AnalysisQuery query) {
        return Result.ok(salesService.userRanking(query));
    }

    @PreAuthorize("@permission.hasPermission('analysis:sales:view')")
    @GetMapping("/dept-ranking")
    public Result<List<RankItemVO>> deptRanking(AnalysisQuery query) {
        return Result.ok(salesService.deptRanking(query));
    }

    @PreAuthorize("@permission.hasPermission('analysis:sales:view')")
    @GetMapping("/pay-method-distribution")
    public Result<List<Map<String, Object>>> payMethodDistribution(AnalysisQuery query) {
        return Result.ok(salesService.payMethodDistribution(query));
    }

    @PreAuthorize("@permission.hasPermission('analysis:sales:view')")
    @GetMapping("/list")
    public Result<PageResult<SalesDetailVO>> list(AnalysisQuery query) {
        return Result.ok(salesService.list(query));
    }

    @PreAuthorize("@permission.hasPermission('analysis:sales:export')")
    @OperationLog(module = "销售分析", type = "EXPORT", name = "销售明细导出")
    @GetMapping("/export")
    public void export(AnalysisQuery query, HttpServletResponse response) throws IOException {
        salesService.export(query, response);
    }
}
