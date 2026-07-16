package com.yunlan.analysis.controller;

import com.yunlan.analysis.engine.AnalysisEngine;
import com.yunlan.analysis.engine.AnalysisSupport;
import com.yunlan.analysis.engine.DimNameService;
import com.yunlan.analysis.engine.Distributions;
import com.yunlan.analysis.engine.StatTable;
import com.yunlan.analysis.mapper.DetailMapper;
import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.analysis.vo.CustomerDetailVO;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.yunlan.analysis.engine.AnalysisEngine.lng;

/**
 * 客户分析（dws_customer_daily + dwd_customer_detail，仅统计不做跟进）
 */
@RestController
@RequestMapping("/api/analysis/customers")
public class CustomersController {

    private static final String SUMMARY_EXPR =
            "IFNULL(SUM(new_customer_count),0) AS newCustomerCount, IFNULL(SUM(deal_customer_count),0) AS dealCustomerCount, "
            + "IFNULL(SUM(lost_customer_count),0) AS lostCustomerCount, IFNULL(SUM(invalid_customer_count),0) AS invalidCustomerCount, "
            + "IFNULL(SUM(repeat_customer_count),0) AS repeatCustomerCount";

    private static final Map<String, String> FIELD_WHITELIST = Map.of(
            "status", "customer_status", "level", "customer_level", "intention", "intention_level");

    private final AnalysisEngine engine;
    private final AnalysisSupport support;
    private final DimNameService names;
    private final DetailMapper detailMapper;

    public CustomersController(AnalysisEngine engine, AnalysisSupport support,
                               DimNameService names, DetailMapper detailMapper) {
        this.engine = engine;
        this.support = support;
        this.names = names;
        this.detailMapper = detailMapper;
    }

    @PreAuthorize("@permission.hasPermission('analysis:customers:view')")
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        Map<String, Object> m = engine.summary(StatTable.CUSTOMER_DAILY, SUMMARY_EXPR, q, p);
        Map<String, Object> result = new HashMap<>(m);
        BigDecimal newCount = BigDecimal.valueOf(lng(m.get("newCustomerCount")));
        result.put("dealRate", MathUtil.rate(BigDecimal.valueOf(lng(m.get("dealCustomerCount"))), newCount));
        result.put("lostRate", MathUtil.rate(BigDecimal.valueOf(lng(m.get("lostCustomerCount"))), newCount));
        result.put("repeatRate", MathUtil.rate(BigDecimal.valueOf(lng(m.get("repeatCustomerCount"))),
                BigDecimal.valueOf(lng(m.get("dealCustomerCount")))));
        return Result.ok(result);
    }

    @PreAuthorize("@permission.hasPermission('analysis:customers:view')")
    @GetMapping("/trend")
    public Result<List<TrendPointVO>> trend(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.trend(StatTable.CUSTOMER_DAILY, "IFNULL(SUM(new_customer_count),0)", q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:customers:view')")
    @GetMapping("/deal-trend")
    public Result<List<TrendPointVO>> dealTrend(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.trend(StatTable.CUSTOMER_DAILY, "IFNULL(SUM(deal_customer_count),0)", q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:customers:view')")
    @GetMapping("/channel-distribution")
    public Result<List<RankItemVO>> channelDistribution(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        List<RankItemVO> items = engine.groupAgg(StatTable.CUSTOMER_DAILY, "channel_id", "channel_id",
                "IFNULL(SUM(new_customer_count),0)", "IFNULL(SUM(deal_customer_count),0)", "channel_id > 0", 50, q, p);
        return Result.ok(names.resolve(items, "channel"));
    }

    /** field: status / level / intention（DWD 明细分布） */
    @PreAuthorize("@permission.hasPermission('analysis:customers:view')")
    @GetMapping("/{field}-distribution")
    public Result<List<RankItemVO>> fieldDistribution(@PathVariable String field, AnalysisQuery q) {
        String column = FIELD_WHITELIST.get(field);
        if (column == null) {
            return Result.fail("不支持的分布类型");
        }
        DataPermissionCondition p = support.prepare(q);
        List<RankItemVO> items = detailMapper.selectCustomerFieldDistribution(q, p, column);
        translateFieldNames(field, items);
        return Result.ok(Distributions.fillRate(items));
    }

    @PreAuthorize("@permission.hasPermission('analysis:customers:view')")
    @GetMapping("/region-distribution")
    public Result<List<RankItemVO>> regionDistribution(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.groupAgg(StatTable.REGION_DAILY, "province", "province",
                "IFNULL(SUM(customer_count),0)", null, "province <> ''", 34, q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:customers:view')")
    @GetMapping("/value-segmentation")
    public Result<List<RankItemVO>> valueSegmentation(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(Distributions.fillRate(detailMapper.selectCustomerValueSegmentation(q, p)));
    }

    @PreAuthorize("@permission.hasPermission('analysis:customers:view')")
    @GetMapping("/user-ranking")
    public Result<List<RankItemVO>> userRanking(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        List<RankItemVO> items = engine.groupAgg(StatTable.CUSTOMER_DAILY, "sales_user_id", "sales_user_id",
                "IFNULL(SUM(new_customer_count),0)", "IFNULL(SUM(deal_customer_count),0)", "sales_user_id > 0", 20, q, p);
        return Result.ok(names.resolve(items, "user"));
    }

    @PreAuthorize("@permission.hasPermission('analysis:customers:view')")
    @GetMapping("/dept-ranking")
    public Result<List<RankItemVO>> deptRanking(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        List<RankItemVO> items = engine.groupAgg(StatTable.CUSTOMER_DAILY, "dept_id", "dept_id",
                "IFNULL(SUM(new_customer_count),0)", "IFNULL(SUM(deal_customer_count),0)", "dept_id > 0", 20, q, p);
        return Result.ok(names.resolve(items, "dept"));
    }

    @PreAuthorize("@permission.hasPermission('analysis:customers:view')")
    @GetMapping("/list")
    public Result<PageResult<CustomerDetailVO>> list(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        boolean showPhone = SecurityUtil.getLoginUser().hasPermission("data:sensitive:phone:view");
        long total = detailMapper.countCustomer(q, p);
        return Result.ok(new PageResult<>(total,
                total == 0 ? List.of() : detailMapper.selectCustomerPage(q, p, showPhone)));
    }

    @PreAuthorize("@permission.hasPermission('analysis:customers:export')")
    @OperationLog(module = "客户分析", type = "EXPORT", name = "客户明细导出")
    @GetMapping("/export")
    public void export(AnalysisQuery q, HttpServletResponse response) throws IOException {
        DataPermissionCondition p = support.prepare(q);
        boolean showPhone = SecurityUtil.getLoginUser().hasPermission("data:sensitive:phone:view");
        ExcelExportUtil.writeByCursor(response, "客户明细导出", CustomerDetailVO.class,
                lastId -> detailMapper.selectCustomerCursor(q, p, showPhone, lastId, ExcelExportUtil.BATCH_SIZE),
                CustomerDetailVO::getId);
    }

    private void translateFieldNames(String field, List<RankItemVO> items) {
        Map<String, String> labels = switch (field) {
            case "status" -> Map.of("1", "潜在", "2", "意向", "3", "成交", "4", "流失", "5", "无效");
            case "level" -> Map.of("1", "普通", "2", "银牌", "3", "金牌", "4", "钻石");
            case "intention" -> Map.of("HIGH", "高意向", "MIDDLE", "中意向", "LOW", "低意向", "NONE", "无意向");
            default -> Map.of();
        };
        for (RankItemVO item : items) {
            item.setName(labels.getOrDefault(item.getName(), item.getName()));
        }
    }
}
