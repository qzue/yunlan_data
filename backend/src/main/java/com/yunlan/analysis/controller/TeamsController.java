package com.yunlan.analysis.controller;

import com.yunlan.analysis.engine.AnalysisEngine;
import com.yunlan.analysis.engine.AnalysisSupport;
import com.yunlan.analysis.engine.StatTable;
import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.analysis.vo.RankItemVO;
import com.yunlan.common.datapermission.DataPermissionCondition;
import com.yunlan.common.excel.ExcelExportUtil;
import com.yunlan.common.log.OperationLog;
import com.yunlan.common.result.Result;
import com.yunlan.common.util.MathUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.yunlan.analysis.engine.AnalysisEngine.dec;
import static com.yunlan.analysis.engine.AnalysisEngine.lng;

/**
 * 团队分析（dws_team_daily）
 */
@RestController
@RequestMapping("/api/analysis/teams")
public class TeamsController {

    private static final String SUMMARY_EXPR =
            "IFNULL(SUM(lead_count),0) AS leadCount, IFNULL(SUM(valid_lead_count),0) AS validLeadCount, "
            + "IFNULL(SUM(customer_count),0) AS customerCount, IFNULL(SUM(deal_customer_count),0) AS dealCustomerCount, "
            + "IFNULL(SUM(order_count),0) AS orderCount, IFNULL(SUM(paid_order_count),0) AS paidOrderCount, "
            + "IFNULL(SUM(sales_amount),0) AS salesAmount, IFNULL(SUM(actual_amount),0) AS actualAmount, "
            + "IFNULL(SUM(refund_amount),0) AS refundAmount, "
            + "COUNT(DISTINCT CASE WHEN sales_user_id > 0 THEN sales_user_id END) AS memberCount";

    /** 新销售 = 入职 90 天内（常量表达式，无用户输入） */
    private static final String NEW_USER_WHERE =
            "sales_user_id IN (SELECT user_id FROM dim_sales_user WHERE deleted = 0 "
            + "AND entry_date >= DATE_SUB(CURDATE(), INTERVAL 90 DAY))";
    private static final String OLD_USER_WHERE =
            "sales_user_id IN (SELECT user_id FROM dim_sales_user WHERE deleted = 0 "
            + "AND (entry_date IS NULL OR entry_date < DATE_SUB(CURDATE(), INTERVAL 90 DAY)))";

    private final AnalysisEngine engine;
    private final AnalysisSupport support;

    public TeamsController(AnalysisEngine engine, AnalysisSupport support) {
        this.engine = engine;
        this.support = support;
    }

    @PreAuthorize("@permission.hasPermission('analysis:teams:view')")
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        Map<String, Object> m = engine.summary(StatTable.TEAM_DAILY, SUMMARY_EXPR, q, p);
        Map<String, Object> result = new HashMap<>(m);
        long members = lng(m.get("memberCount"));
        result.put("perCapitaAmount", MathUtil.avg(dec(m.get("salesAmount")), members));
        result.put("perCapitaOrder", MathUtil.avg(BigDecimal.valueOf(lng(m.get("orderCount"))), members));
        result.put("perCapitaCustomer", MathUtil.avg(BigDecimal.valueOf(lng(m.get("customerCount"))), members));
        result.put("refundRate", MathUtil.rate(dec(m.get("refundAmount")), dec(m.get("salesAmount"))));
        result.put("leadConvertRate", MathUtil.rate(BigDecimal.valueOf(lng(m.get("customerCount"))),
                BigDecimal.valueOf(lng(m.get("validLeadCount")))));
        result.put("customerDealRate", MathUtil.rate(BigDecimal.valueOf(lng(m.get("dealCustomerCount"))),
                BigDecimal.valueOf(lng(m.get("customerCount")))));
        return Result.ok(result);
    }

    @PreAuthorize("@permission.hasPermission('analysis:teams:view')")
    @GetMapping("/dept-ranking")
    public Result<List<RankItemVO>> deptRanking(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.groupAgg(StatTable.TEAM_DAILY, "MAX(dept_name)", "dept_id",
                "IFNULL(SUM(sales_amount),0)", "IFNULL(SUM(paid_order_count),0)", "dept_id > 0", 20, q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:teams:view')")
    @GetMapping("/user-ranking")
    public Result<List<RankItemVO>> userRanking(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.groupAgg(StatTable.TEAM_DAILY, "MAX(sales_user_name)", "sales_user_id",
                "IFNULL(SUM(sales_amount),0)", "IFNULL(SUM(paid_order_count),0)", "sales_user_id > 0", 20, q, p));
    }

    /** 团队趋势对比：按日期 × 部门 分组 */
    @PreAuthorize("@permission.hasPermission('analysis:teams:view')")
    @GetMapping("/trend-compare")
    public Result<List<Map<String, Object>>> trendCompare(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        String dateExpr = AnalysisEngine.granularityExpr(q.getTimeGranularity());
        return Result.ok(engine.rows(StatTable.TEAM_DAILY,
                dateExpr + " AS statDate, dept_id AS deptId, MAX(dept_name) AS deptName, "
                        + "IFNULL(SUM(sales_amount),0) AS salesAmount",
                "statDate, dept_id", "statDate, dept_id", null, "dept_id > 0", q, p));
    }

    /** 销售个人画像（雷达图五维） */
    @PreAuthorize("@permission.hasPermission('analysis:teams:view')")
    @GetMapping("/user-profile")
    public Result<Map<String, Object>> userProfile(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        Map<String, Object> m = engine.summary(StatTable.TEAM_DAILY, SUMMARY_EXPR, q, p);
        Map<String, Object> result = new HashMap<>(m);
        result.put("avgOrderAmount", MathUtil.avg(dec(m.get("actualAmount")), lng(m.get("paidOrderCount"))));
        result.put("leadConvertRate", MathUtil.rate(BigDecimal.valueOf(lng(m.get("customerCount"))),
                BigDecimal.valueOf(lng(m.get("validLeadCount")))));
        result.put("customerDealRate", MathUtil.rate(BigDecimal.valueOf(lng(m.get("dealCustomerCount"))),
                BigDecimal.valueOf(lng(m.get("customerCount")))));
        result.put("refundRate", MathUtil.rate(dec(m.get("refundAmount")), dec(m.get("salesAmount"))));
        return Result.ok(result);
    }

    /** 部门贡献占比 */
    @PreAuthorize("@permission.hasPermission('analysis:teams:view')")
    @GetMapping("/contribution")
    public Result<List<RankItemVO>> contribution(AnalysisQuery q) {
        return deptRanking(q);
    }

    /** 新老销售对比（新 = 入职 90 天内） */
    @PreAuthorize("@permission.hasPermission('analysis:teams:view')")
    @GetMapping("/new-old-user-compare")
    public Result<Map<String, Object>> newOldCompare(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        Map<String, Object> result = new HashMap<>();
        result.put("newUsers", engine.rows(StatTable.TEAM_DAILY, SUMMARY_EXPR, null, null, null, NEW_USER_WHERE, q, p)
                .stream().findFirst().orElse(Map.of()));
        result.put("oldUsers", engine.rows(StatTable.TEAM_DAILY, SUMMARY_EXPR, null, null, null, OLD_USER_WHERE, q, p)
                .stream().findFirst().orElse(Map.of()));
        return Result.ok(result);
    }

    @PreAuthorize("@permission.hasPermission('analysis:teams:view')")
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(AnalysisQuery q) {
        return Result.ok(teamRows(q));
    }

    @PreAuthorize("@permission.hasPermission('analysis:teams:export')")
    @OperationLog(module = "团队分析", type = "EXPORT", name = "团队分析导出")
    @GetMapping("/export")
    public void export(AnalysisQuery q, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> rows = teamRows(q);
        List<List<Object>> data = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            data.add(List.of(row.get("deptName"), row.get("salesUserName"), row.get("leadCount"),
                    row.get("customerCount"), row.get("dealCustomerCount"), row.get("orderCount"),
                    row.get("salesAmount"), row.get("actualAmount"), row.get("refundAmount")));
        }
        ExcelExportUtil.writeDynamic(response, "团队分析导出",
                List.of("部门", "销售人员", "线索数", "客户数", "成交客户", "订单数",
                        "销售额", "实收金额", "退款金额"), data);
    }

    private List<Map<String, Object>> teamRows(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return engine.rows(StatTable.TEAM_DAILY,
                "dept_id AS deptId, MAX(dept_name) AS deptName, sales_user_id AS salesUserId, "
                        + "MAX(sales_user_name) AS salesUserName, IFNULL(SUM(lead_count),0) AS leadCount, "
                        + "IFNULL(SUM(customer_count),0) AS customerCount, IFNULL(SUM(deal_customer_count),0) AS dealCustomerCount, "
                        + "IFNULL(SUM(order_count),0) AS orderCount, IFNULL(SUM(sales_amount),0) AS salesAmount, "
                        + "IFNULL(SUM(actual_amount),0) AS actualAmount, IFNULL(SUM(refund_amount),0) AS refundAmount",
                "dept_id, sales_user_id", "salesAmount DESC", 200, "sales_user_id > 0", q, p);
    }
}
