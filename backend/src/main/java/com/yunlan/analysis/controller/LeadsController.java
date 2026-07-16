package com.yunlan.analysis.controller;

import com.yunlan.analysis.engine.AnalysisEngine;
import com.yunlan.analysis.engine.AnalysisSupport;
import com.yunlan.analysis.engine.DimNameService;
import com.yunlan.analysis.engine.Distributions;
import com.yunlan.analysis.engine.StatTable;
import com.yunlan.analysis.mapper.DetailMapper;
import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.analysis.vo.LeadDetailVO;
import com.yunlan.analysis.vo.RankItemVO;
import com.yunlan.analysis.vo.TrendPointVO;
import com.yunlan.common.datapermission.DataPermissionCondition;
import com.yunlan.common.excel.ExcelExportUtil;
import com.yunlan.common.log.OperationLog;
import com.yunlan.common.result.PageResult;
import com.yunlan.common.result.Result;
import com.yunlan.common.security.SecurityUtil;
import com.yunlan.common.util.MathUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.yunlan.analysis.engine.AnalysisEngine.lng;

/**
 * 线索分析（dws_lead_daily + dwd_lead_detail，仅统计不做流转）
 */
@RestController
@RequestMapping("/api/analysis/leads")
public class LeadsController {

    private static final String SUMMARY_EXPR =
            "IFNULL(SUM(lead_count),0) AS leadCount, IFNULL(SUM(valid_lead_count),0) AS validLeadCount, "
            + "IFNULL(SUM(invalid_lead_count),0) AS invalidLeadCount, IFNULL(SUM(duplicate_lead_count),0) AS duplicateLeadCount, "
            + "IFNULL(SUM(converted_lead_count),0) AS convertedLeadCount, "
            + "IFNULL(SUM(high_intention_count),0) AS highIntentionCount, IFNULL(SUM(middle_intention_count),0) AS middleIntentionCount, "
            + "IFNULL(SUM(low_intention_count),0) AS lowIntentionCount, IFNULL(SUM(no_intention_count),0) AS noIntentionCount, "
            + "IFNULL(SUM(avg_first_contact_minutes * lead_count) / NULLIF(SUM(lead_count), 0), 0) AS avgFirstContactMinutes";

    private final AnalysisEngine engine;
    private final AnalysisSupport support;
    private final DimNameService names;
    private final DetailMapper detailMapper;

    public LeadsController(AnalysisEngine engine, AnalysisSupport support,
                           DimNameService names, DetailMapper detailMapper) {
        this.engine = engine;
        this.support = support;
        this.names = names;
        this.detailMapper = detailMapper;
    }

    @PreAuthorize("@permission.hasPermission('analysis:leads:view')")
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        Map<String, Object> m = engine.summary(StatTable.LEAD_DAILY, SUMMARY_EXPR, q, p);
        Map<String, Object> result = new HashMap<>(m);
        BigDecimal leadCount = BigDecimal.valueOf(lng(m.get("leadCount")));
        result.put("validRate", MathUtil.rate(BigDecimal.valueOf(lng(m.get("validLeadCount"))), leadCount));
        result.put("duplicateRate", MathUtil.rate(BigDecimal.valueOf(lng(m.get("duplicateLeadCount"))), leadCount));
        result.put("convertRate", MathUtil.rate(BigDecimal.valueOf(lng(m.get("convertedLeadCount"))),
                BigDecimal.valueOf(lng(m.get("validLeadCount")))));
        return Result.ok(result);
    }

    @PreAuthorize("@permission.hasPermission('analysis:leads:view')")
    @GetMapping("/trend")
    public Result<List<TrendPointVO>> trend(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.trend(StatTable.LEAD_DAILY, "IFNULL(SUM(lead_count),0)", q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:leads:view')")
    @GetMapping("/channel-distribution")
    public Result<List<RankItemVO>> channelDistribution(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        List<RankItemVO> items = engine.groupAgg(StatTable.LEAD_DAILY, "channel_id", "channel_id",
                "IFNULL(SUM(lead_count),0)", "IFNULL(SUM(valid_lead_count),0)", "channel_id > 0", 50, q, p);
        return Result.ok(names.resolve(items, "channel"));
    }

    @PreAuthorize("@permission.hasPermission('analysis:leads:view')")
    @GetMapping("/channel-ranking")
    public Result<List<RankItemVO>> channelRanking(AnalysisQuery q) {
        return channelDistribution(q);
    }

    @PreAuthorize("@permission.hasPermission('analysis:leads:view')")
    @GetMapping("/status-distribution")
    public Result<List<RankItemVO>> statusDistribution(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        Map<String, Object> m = engine.summary(StatTable.LEAD_DAILY, SUMMARY_EXPR, q, p);
        return Result.ok(Distributions.fromSummary(m, new String[][]{
                {"validLeadCount", "有效"}, {"invalidLeadCount", "无效"},
                {"duplicateLeadCount", "重复"}, {"convertedLeadCount", "已转客户"}}));
    }

    @PreAuthorize("@permission.hasPermission('analysis:leads:view')")
    @GetMapping("/intention-distribution")
    public Result<List<RankItemVO>> intentionDistribution(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        Map<String, Object> m = engine.summary(StatTable.LEAD_DAILY, SUMMARY_EXPR, q, p);
        return Result.ok(Distributions.fromSummary(m, new String[][]{
                {"highIntentionCount", "高意向"}, {"middleIntentionCount", "中意向"},
                {"lowIntentionCount", "低意向"}, {"noIntentionCount", "无意向"}}));
    }

    @PreAuthorize("@permission.hasPermission('analysis:leads:view')")
    @GetMapping("/region-distribution")
    public Result<List<RankItemVO>> regionDistribution(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.groupAgg(StatTable.REGION_DAILY, "province", "province",
                "IFNULL(SUM(lead_count),0)", null, "province <> ''", 34, q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:leads:view')")
    @GetMapping("/user-ranking")
    public Result<List<RankItemVO>> userRanking(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        List<RankItemVO> items = engine.groupAgg(StatTable.LEAD_DAILY, "sales_user_id", "sales_user_id",
                "IFNULL(SUM(lead_count),0)", "IFNULL(SUM(converted_lead_count),0)", "sales_user_id > 0", 20, q, p);
        return Result.ok(names.resolve(items, "user"));
    }

    @PreAuthorize("@permission.hasPermission('analysis:leads:view')")
    @GetMapping("/dept-ranking")
    public Result<List<RankItemVO>> deptRanking(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        List<RankItemVO> items = engine.groupAgg(StatTable.LEAD_DAILY, "dept_id", "dept_id",
                "IFNULL(SUM(lead_count),0)", "IFNULL(SUM(converted_lead_count),0)", "dept_id > 0", 20, q, p);
        return Result.ok(names.resolve(items, "dept"));
    }

    @PreAuthorize("@permission.hasPermission('analysis:leads:view')")
    @GetMapping("/first-response-distribution")
    public Result<List<RankItemVO>> firstResponseDistribution(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(Distributions.fillRate(detailMapper.selectLeadFirstResponseDistribution(q, p)));
    }

    @PreAuthorize("@permission.hasPermission('analysis:leads:view')")
    @GetMapping("/list")
    public Result<PageResult<LeadDetailVO>> list(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        boolean showPhone = SecurityUtil.getLoginUser().hasPermission("data:sensitive:phone:view");
        long total = detailMapper.countLead(q, p);
        return Result.ok(new PageResult<>(total,
                total == 0 ? List.of() : detailMapper.selectLeadPage(q, p, showPhone)));
    }

    @PreAuthorize("@permission.hasPermission('analysis:leads:export')")
    @OperationLog(module = "线索分析", type = "EXPORT", name = "线索明细导出")
    @GetMapping("/export")
    public void export(AnalysisQuery q, HttpServletResponse response) throws IOException {
        DataPermissionCondition p = support.prepare(q);
        boolean showPhone = SecurityUtil.getLoginUser().hasPermission("data:sensitive:phone:view");
        ExcelExportUtil.writeByCursor(response, "线索明细导出", LeadDetailVO.class,
                lastId -> detailMapper.selectLeadCursor(q, p, showPhone, lastId, ExcelExportUtil.BATCH_SIZE),
                LeadDetailVO::getId);
    }
}
