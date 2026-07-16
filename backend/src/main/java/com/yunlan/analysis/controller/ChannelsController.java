package com.yunlan.analysis.controller;

import com.yunlan.analysis.engine.AnalysisEngine;
import com.yunlan.analysis.engine.AnalysisSupport;
import com.yunlan.analysis.engine.DimNameService;
import com.yunlan.analysis.engine.StatTable;
import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.analysis.vo.FunnelStageVO;
import com.yunlan.analysis.vo.RankItemVO;
import com.yunlan.analysis.vo.TrendPointVO;
import com.yunlan.common.datapermission.DataPermissionCondition;
import com.yunlan.common.excel.ExcelExportUtil;
import com.yunlan.common.log.OperationLog;
import com.yunlan.common.result.Result;
import com.yunlan.common.util.MathUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
 * 渠道分析（dws_channel_daily，含成本与 ROI）
 */
@RestController
@RequestMapping("/api/analysis/channels")
public class ChannelsController {

    private static final String SUMMARY_EXPR =
            "COUNT(DISTINCT CASE WHEN channel_id > 0 THEN channel_id END) AS channelCount, "
            + "IFNULL(SUM(cost_amount),0) AS costAmount, IFNULL(SUM(impression_count),0) AS impressionCount, "
            + "IFNULL(SUM(click_count),0) AS clickCount, IFNULL(SUM(form_count),0) AS formCount, "
            + "IFNULL(SUM(lead_count),0) AS leadCount, IFNULL(SUM(valid_lead_count),0) AS validLeadCount, "
            + "IFNULL(SUM(customer_count),0) AS customerCount, IFNULL(SUM(deal_customer_count),0) AS dealCustomerCount, "
            + "IFNULL(SUM(order_count),0) AS orderCount, IFNULL(SUM(paid_order_count),0) AS paidOrderCount, "
            + "IFNULL(SUM(sales_amount),0) AS salesAmount, IFNULL(SUM(actual_amount),0) AS actualAmount, "
            + "IFNULL(SUM(refund_amount),0) AS refundAmount";

    private static final String CHANNEL_ROW_EXPR =
            "channel_id AS channelId, MAX(channel_name) AS channelName, MAX(channel_type) AS channelType, "
            + "IFNULL(SUM(cost_amount),0) AS costAmount, IFNULL(SUM(lead_count),0) AS leadCount, "
            + "IFNULL(SUM(valid_lead_count),0) AS validLeadCount, IFNULL(SUM(customer_count),0) AS customerCount, "
            + "IFNULL(SUM(deal_customer_count),0) AS dealCustomerCount, IFNULL(SUM(order_count),0) AS orderCount, "
            + "IFNULL(SUM(sales_amount),0) AS salesAmount, IFNULL(SUM(actual_amount),0) AS actualAmount, "
            + "IFNULL(SUM(refund_amount),0) AS refundAmount";

    private final AnalysisEngine engine;
    private final AnalysisSupport support;
    private final DimNameService names;

    public ChannelsController(AnalysisEngine engine, AnalysisSupport support, DimNameService names) {
        this.engine = engine;
        this.support = support;
        this.names = names;
    }

    @PreAuthorize("@permission.hasPermission('analysis:channels:view')")
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        Map<String, Object> m = engine.summary(StatTable.CHANNEL_DAILY, SUMMARY_EXPR, q, p);
        Map<String, Object> result = new HashMap<>(m);
        BigDecimal cost = dec(m.get("costAmount"));
        result.put("clickRate", MathUtil.rate(BigDecimal.valueOf(lng(m.get("clickCount"))),
                BigDecimal.valueOf(lng(m.get("impressionCount")))));
        result.put("formConvertRate", MathUtil.rate(BigDecimal.valueOf(lng(m.get("formCount"))),
                BigDecimal.valueOf(lng(m.get("clickCount")))));
        result.put("leadCost", MathUtil.avg(cost, lng(m.get("leadCount"))));
        result.put("customerCost", MathUtil.avg(cost, lng(m.get("customerCount"))));
        result.put("dealCost", MathUtil.avg(cost, lng(m.get("dealCustomerCount"))));
        result.put("avgOrderAmount", MathUtil.avg(dec(m.get("actualAmount")), lng(m.get("paidOrderCount"))));
        result.put("leadConvertRate", MathUtil.rate(BigDecimal.valueOf(lng(m.get("customerCount"))),
                BigDecimal.valueOf(lng(m.get("validLeadCount")))));
        result.put("customerDealRate", MathUtil.rate(BigDecimal.valueOf(lng(m.get("dealCustomerCount"))),
                BigDecimal.valueOf(lng(m.get("customerCount")))));
        result.put("roi", MathUtil.rate(dec(m.get("actualAmount")), cost));
        return Result.ok(result);
    }

    /** rankBy: sales / lead / customer / roi */
    @PreAuthorize("@permission.hasPermission('analysis:channels:view')")
    @GetMapping("/{rankBy}-ranking")
    public Result<List<RankItemVO>> ranking(@PathVariable String rankBy, AnalysisQuery q) {
        String valueExpr = switch (rankBy) {
            case "sales" -> "IFNULL(SUM(sales_amount),0)";
            case "lead" -> "IFNULL(SUM(lead_count),0)";
            case "customer" -> "IFNULL(SUM(customer_count),0)";
            case "roi" -> "IFNULL(SUM(actual_amount) / NULLIF(SUM(cost_amount), 0), 0)";
            default -> null;
        };
        if (valueExpr == null) {
            return Result.fail("不支持的排行类型");
        }
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.groupAgg(StatTable.CHANNEL_DAILY, "MAX(channel_name)",
                "channel_id", valueExpr, "IFNULL(SUM(order_count),0)", "channel_id > 0", 50, q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:channels:view')")
    @GetMapping("/cost-trend")
    public Result<List<TrendPointVO>> costTrend(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.trend(StatTable.CHANNEL_DAILY, "IFNULL(SUM(cost_amount),0)", q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:channels:view')")
    @GetMapping("/sales-trend")
    public Result<List<TrendPointVO>> salesTrend(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.trend(StatTable.CHANNEL_DAILY, "IFNULL(SUM(sales_amount),0)", q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:channels:view')")
    @GetMapping("/funnel")
    public Result<List<FunnelStageVO>> funnel(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        Map<String, Object> m = engine.summary(StatTable.FUNNEL_DAILY,
                "IFNULL(SUM(impression_count),0) AS impressionCount, IFNULL(SUM(click_count),0) AS clickCount, "
                + "IFNULL(SUM(form_count),0) AS formCount, IFNULL(SUM(lead_count),0) AS leadCount, "
                + "IFNULL(SUM(valid_lead_count),0) AS validLeadCount, IFNULL(SUM(customer_count),0) AS customerCount, "
                + "IFNULL(SUM(deal_customer_count),0) AS dealCustomerCount, IFNULL(SUM(paid_order_count),0) AS paidOrderCount",
                q, p);
        return Result.ok(FunnelsController.buildStages(m, true));
    }

    @PreAuthorize("@permission.hasPermission('analysis:channels:view')")
    @GetMapping("/type-distribution")
    public Result<List<RankItemVO>> typeDistribution(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        List<RankItemVO> items = engine.groupAgg(StatTable.CHANNEL_DAILY, "channel_type", "channel_type",
                "IFNULL(SUM(sales_amount),0)", "IFNULL(SUM(lead_count),0)", "channel_type > 0", 20, q, p);
        return Result.ok(names.resolve(items, "channelType"));
    }

    /** 渠道质量矩阵：X 线索量 Y ROI 气泡 实收 颜色 渠道类型 */
    @PreAuthorize("@permission.hasPermission('analysis:channels:view')")
    @GetMapping("/quality-matrix")
    public Result<List<Map<String, Object>>> qualityMatrix(AnalysisQuery q) {
        return Result.ok(channelRows(q));
    }

    @PreAuthorize("@permission.hasPermission('analysis:channels:view')")
    @GetMapping("/compare")
    public Result<List<Map<String, Object>>> compare(AnalysisQuery q) {
        return Result.ok(channelRows(q));
    }

    @PreAuthorize("@permission.hasPermission('analysis:channels:view')")
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(AnalysisQuery q) {
        return Result.ok(channelRows(q));
    }

    @PreAuthorize("@permission.hasPermission('analysis:channels:export')")
    @OperationLog(module = "渠道分析", type = "EXPORT", name = "渠道分析导出")
    @GetMapping("/export")
    public void export(AnalysisQuery q, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> rows = channelRows(q);
        List<List<Object>> data = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            data.add(List.of(row.get("channelName"), row.get("costAmount"), row.get("leadCount"),
                    row.get("validLeadCount"), row.get("customerCount"), row.get("dealCustomerCount"),
                    row.get("orderCount"), row.get("salesAmount"), row.get("actualAmount"),
                    row.get("refundAmount"), row.get("leadCost"), row.get("dealCost"), row.get("roi")));
        }
        ExcelExportUtil.writeDynamic(response, "渠道分析导出",
                List.of("渠道", "成本", "线索数", "有效线索", "客户数", "成交客户", "订单数",
                        "销售额", "实收金额", "退款金额", "线索成本", "成交成本", "ROI"), data);
    }

    private List<Map<String, Object>> channelRows(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        List<Map<String, Object>> rows = engine.rows(StatTable.CHANNEL_DAILY, CHANNEL_ROW_EXPR,
                "channel_id", "salesAmount DESC", 100, "channel_id > 0", q, p);
        for (Map<String, Object> row : rows) {
            BigDecimal cost = dec(row.get("costAmount"));
            row.put("leadCost", MathUtil.avg(cost, lng(row.get("leadCount"))));
            row.put("dealCost", MathUtil.avg(cost, lng(row.get("dealCustomerCount"))));
            row.put("roi", MathUtil.rate(dec(row.get("actualAmount")), cost));
            row.put("leadConvertRate", MathUtil.rate(dec(row.get("customerCount")), dec(row.get("validLeadCount"))));
            row.put("customerDealRate", MathUtil.rate(dec(row.get("dealCustomerCount")), dec(row.get("customerCount"))));
        }
        return rows;
    }
}
