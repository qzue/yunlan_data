package com.yunlan.analysis.controller;

import com.yunlan.analysis.engine.AnalysisEngine;
import com.yunlan.analysis.engine.AnalysisSupport;
import com.yunlan.analysis.engine.DimNameService;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.yunlan.analysis.engine.AnalysisEngine.dec;
import static com.yunlan.analysis.engine.AnalysisEngine.lng;

/**
 * 地域分析（dws_region_daily）
 */
@RestController
@RequestMapping("/api/analysis/regions")
public class RegionsController {

    private static final String SUMMARY_EXPR =
            "COUNT(DISTINCT CASE WHEN province <> '' THEN province END) AS provinceCount, "
            + "COUNT(DISTINCT CASE WHEN city <> '' THEN city END) AS cityCount, "
            + "IFNULL(SUM(lead_count),0) AS leadCount, IFNULL(SUM(customer_count),0) AS customerCount, "
            + "IFNULL(SUM(deal_customer_count),0) AS dealCustomerCount, IFNULL(SUM(order_count),0) AS orderCount, "
            + "IFNULL(SUM(sales_amount),0) AS salesAmount, IFNULL(SUM(actual_amount),0) AS actualAmount";

    private final AnalysisEngine engine;
    private final AnalysisSupport support;
    private final DimNameService names;

    public RegionsController(AnalysisEngine engine, AnalysisSupport support, DimNameService names) {
        this.engine = engine;
        this.support = support;
        this.names = names;
    }

    @PreAuthorize("@permission.hasPermission('analysis:regions:view')")
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        Map<String, Object> m = engine.summary(StatTable.REGION_DAILY, SUMMARY_EXPR, q, p);
        Map<String, Object> result = new HashMap<>(m);
        result.put("avgOrderAmount", MathUtil.avg(dec(m.get("actualAmount")), lng(m.get("orderCount"))));
        return Result.ok(result);
    }

    /** 地图热力数据：省份 -> 销售额 */
    @PreAuthorize("@permission.hasPermission('analysis:regions:view')")
    @GetMapping("/map")
    public Result<List<RankItemVO>> map(AnalysisQuery q) {
        return provinceRanking(q);
    }

    @PreAuthorize("@permission.hasPermission('analysis:regions:view')")
    @GetMapping("/province-ranking")
    public Result<List<RankItemVO>> provinceRanking(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.groupAgg(StatTable.REGION_DAILY, "province", "province",
                "IFNULL(SUM(sales_amount),0)", "IFNULL(SUM(order_count),0)", "province <> ''", 34, q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:regions:view')")
    @GetMapping("/city-ranking")
    public Result<List<RankItemVO>> cityRanking(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.groupAgg(StatTable.REGION_DAILY, "city", "city",
                "IFNULL(SUM(sales_amount),0)", "IFNULL(SUM(order_count),0)", "city <> ''", 50, q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:regions:view')")
    @GetMapping("/lead-distribution")
    public Result<List<RankItemVO>> leadDistribution(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.groupAgg(StatTable.REGION_DAILY, "province", "province",
                "IFNULL(SUM(lead_count),0)", null, "province <> ''", 34, q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:regions:view')")
    @GetMapping("/customer-distribution")
    public Result<List<RankItemVO>> customerDistribution(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.groupAgg(StatTable.REGION_DAILY, "province", "province",
                "IFNULL(SUM(customer_count),0)", null, "province <> ''", 34, q, p));
    }

    /** 地域渠道偏好（可配合 province 参数下钻） */
    @PreAuthorize("@permission.hasPermission('analysis:regions:view')")
    @GetMapping("/channel-preference")
    public Result<List<RankItemVO>> channelPreference(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        List<RankItemVO> items = engine.groupAgg(StatTable.REGION_DAILY, "channel_id", "channel_id",
                "IFNULL(SUM(sales_amount),0)", "IFNULL(SUM(lead_count),0)", "channel_id > 0", 50, q, p);
        return Result.ok(names.resolve(items, "channel"));
    }

    /** 地域课程偏好 */
    @PreAuthorize("@permission.hasPermission('analysis:regions:view')")
    @GetMapping("/product-preference")
    public Result<List<RankItemVO>> productPreference(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        List<RankItemVO> items = engine.groupAgg(StatTable.REGION_DAILY, "product_id", "product_id",
                "IFNULL(SUM(sales_amount),0)", "IFNULL(SUM(order_count),0)", "product_id > 0", 50, q, p);
        return Result.ok(names.resolve(items, "product"));
    }

    @PreAuthorize("@permission.hasPermission('analysis:regions:view')")
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(AnalysisQuery q) {
        return Result.ok(regionRows(q));
    }

    @PreAuthorize("@permission.hasPermission('analysis:regions:export')")
    @OperationLog(module = "地域分析", type = "EXPORT", name = "地域分析导出")
    @GetMapping("/export")
    public void export(AnalysisQuery q, HttpServletResponse response) throws IOException {
        List<Map<String, Object>> rows = regionRows(q);
        List<List<Object>> data = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            data.add(List.of(row.get("province"), row.get("city"), row.get("leadCount"),
                    row.get("customerCount"), row.get("orderCount"), row.get("salesAmount"),
                    row.get("actualAmount")));
        }
        ExcelExportUtil.writeDynamic(response, "地域分析导出",
                List.of("省份", "城市", "线索数", "客户数", "订单数", "销售额", "实收金额"), data);
    }

    private List<Map<String, Object>> regionRows(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return engine.rows(StatTable.REGION_DAILY,
                "province, city, IFNULL(SUM(lead_count),0) AS leadCount, "
                        + "IFNULL(SUM(customer_count),0) AS customerCount, IFNULL(SUM(order_count),0) AS orderCount, "
                        + "IFNULL(SUM(sales_amount),0) AS salesAmount, IFNULL(SUM(actual_amount),0) AS actualAmount",
                "province, city", "salesAmount DESC", 200, "province <> ''", q, p);
    }
}
