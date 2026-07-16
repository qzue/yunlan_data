package com.yunlan.analysis.controller;

import com.yunlan.analysis.engine.AnalysisEngine;
import com.yunlan.analysis.engine.AnalysisSupport;
import com.yunlan.analysis.engine.DimNameService;
import com.yunlan.analysis.engine.StatTable;
import com.yunlan.analysis.query.AnalysisQuery;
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
 * 课程产品分析（dws_product_daily）
 */
@RestController
@RequestMapping("/api/analysis/products")
public class ProductsController {

    private static final String SUMMARY_EXPR =
            "COUNT(DISTINCT CASE WHEN product_id > 0 THEN product_id END) AS productCount, "
            + "IFNULL(SUM(lead_count),0) AS leadCount, IFNULL(SUM(customer_count),0) AS customerCount, "
            + "IFNULL(SUM(deal_customer_count),0) AS dealCustomerCount, IFNULL(SUM(order_count),0) AS orderCount, "
            + "IFNULL(SUM(paid_order_count),0) AS paidOrderCount, IFNULL(SUM(sales_amount),0) AS salesAmount, "
            + "IFNULL(SUM(actual_amount),0) AS actualAmount, IFNULL(SUM(refund_amount),0) AS refundAmount";

    private static final String PRODUCT_ROW_EXPR =
            "product_id AS productId, MAX(product_name) AS productName, MAX(product_category) AS productCategory, "
            + "IFNULL(SUM(lead_count),0) AS leadCount, IFNULL(SUM(customer_count),0) AS customerCount, "
            + "IFNULL(SUM(deal_customer_count),0) AS dealCustomerCount, IFNULL(SUM(order_count),0) AS orderCount, "
            + "IFNULL(SUM(paid_order_count),0) AS paidOrderCount, IFNULL(SUM(sales_amount),0) AS salesAmount, "
            + "IFNULL(SUM(actual_amount),0) AS actualAmount, IFNULL(SUM(refund_amount),0) AS refundAmount";

    private final AnalysisEngine engine;
    private final AnalysisSupport support;
    private final DimNameService names;

    public ProductsController(AnalysisEngine engine, AnalysisSupport support, DimNameService names) {
        this.engine = engine;
        this.support = support;
        this.names = names;
    }

    @PreAuthorize("@permission.hasPermission('analysis:products:view')")
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        Map<String, Object> m = engine.summary(StatTable.PRODUCT_DAILY, SUMMARY_EXPR, q, p);
        Map<String, Object> result = new HashMap<>(m);
        result.put("avgOrderAmount", MathUtil.avg(dec(m.get("actualAmount")), lng(m.get("paidOrderCount"))));
        result.put("refundRate", MathUtil.rate(dec(m.get("refundAmount")), dec(m.get("salesAmount"))));
        result.put("dealConvertRate", MathUtil.rate(BigDecimal.valueOf(lng(m.get("dealCustomerCount"))),
                BigDecimal.valueOf(lng(m.get("customerCount")))));
        return Result.ok(result);
    }

    /** rankBy: sales / order / customer / refund */
    @PreAuthorize("@permission.hasPermission('analysis:products:view')")
    @GetMapping("/{rankBy}-ranking")
    public Result<List<RankItemVO>> ranking(@PathVariable String rankBy, AnalysisQuery q) {
        String valueExpr = switch (rankBy) {
            case "sales" -> "IFNULL(SUM(sales_amount),0)";
            case "order" -> "IFNULL(SUM(order_count),0)";
            case "customer" -> "IFNULL(SUM(deal_customer_count),0)";
            case "refund" -> "IFNULL(SUM(refund_amount),0)";
            case "user" -> null; // 单独处理
            default -> null;
        };
        DataPermissionCondition p = support.prepare(q);
        if ("user".equals(rankBy)) {
            List<RankItemVO> items = engine.groupAgg(StatTable.PRODUCT_DAILY, "sales_user_id", "sales_user_id",
                    "IFNULL(SUM(sales_amount),0)", "IFNULL(SUM(order_count),0)", "sales_user_id > 0", 20, q, p);
            return Result.ok(names.resolve(items, "user"));
        }
        if (valueExpr == null) {
            return Result.fail("不支持的排行类型");
        }
        return Result.ok(engine.groupAgg(StatTable.PRODUCT_DAILY, "MAX(product_name)", "product_id",
                valueExpr, "IFNULL(SUM(order_count),0)", "product_id > 0", 50, q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:products:view')")
    @GetMapping("/sales-trend")
    public Result<List<TrendPointVO>> salesTrend(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.trend(StatTable.PRODUCT_DAILY, "IFNULL(SUM(sales_amount),0)", q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:products:view')")
    @GetMapping("/channel-distribution")
    public Result<List<RankItemVO>> channelDistribution(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        List<RankItemVO> items = engine.groupAgg(StatTable.PRODUCT_DAILY, "channel_id", "channel_id",
                "IFNULL(SUM(sales_amount),0)", "IFNULL(SUM(order_count),0)", "channel_id > 0", 50, q, p);
        return Result.ok(names.resolve(items, "channel"));
    }

    @PreAuthorize("@permission.hasPermission('analysis:products:view')")
    @GetMapping("/region-distribution")
    public Result<List<RankItemVO>> regionDistribution(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.groupAgg(StatTable.REGION_DAILY, "province", "province",
                "IFNULL(SUM(sales_amount),0)", "IFNULL(SUM(order_count),0)", "province <> ''", 34, q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:products:view')")
    @GetMapping("/avg-order-compare")
    public Result<List<RankItemVO>> avgOrderCompare(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.groupAgg(StatTable.PRODUCT_DAILY, "MAX(product_name)", "product_id",
                "IFNULL(SUM(actual_amount) / NULLIF(SUM(paid_order_count), 0), 0)",
                "IFNULL(SUM(paid_order_count),0)", "product_id > 0", 50, q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:products:view')")
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(AnalysisQuery q) {
        return Result.ok(productRows(q));
    }

    @PreAuthorize("@permission.hasPermission('analysis:products:export')")
    @OperationLog(module = "课程产品分析", type = "EXPORT", name = "课程产品分析导出")
    @GetMapping("/export")
    public void export(AnalysisQuery q, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> rows = productRows(q);
        List<List<Object>> data = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            data.add(List.of(row.get("productName"), row.get("productCategory"), row.get("leadCount"),
                    row.get("customerCount"), row.get("dealCustomerCount"), row.get("orderCount"),
                    row.get("salesAmount"), row.get("actualAmount"), row.get("refundAmount"),
                    row.get("avgOrderAmount"), row.get("refundRate")));
        }
        ExcelExportUtil.writeDynamic(response, "课程产品分析导出",
                List.of("课程产品", "分类", "线索数", "客户数", "成交客户", "订单数",
                        "销售额", "实收金额", "退款金额", "客单价", "退款率"), data);
    }

    private List<Map<String, Object>> productRows(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        List<Map<String, Object>> rows = engine.rows(StatTable.PRODUCT_DAILY, PRODUCT_ROW_EXPR,
                "product_id", "salesAmount DESC", 100, "product_id > 0", q, p);
        for (Map<String, Object> row : rows) {
            row.put("avgOrderAmount", MathUtil.avg(dec(row.get("actualAmount")), lng(row.get("paidOrderCount"))));
            row.put("refundRate", MathUtil.rate(dec(row.get("refundAmount")), dec(row.get("salesAmount"))));
        }
        return rows;
    }
}
