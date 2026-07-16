package com.yunlan.analysis.controller;

import com.yunlan.analysis.engine.AnalysisEngine;
import com.yunlan.analysis.engine.AnalysisSupport;
import com.yunlan.analysis.engine.DimNameService;
import com.yunlan.analysis.engine.Distributions;
import com.yunlan.analysis.engine.StatTable;
import com.yunlan.analysis.mapper.DetailMapper;
import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.analysis.vo.RankItemVO;
import com.yunlan.analysis.vo.RefundDetailVO;
import com.yunlan.analysis.vo.TrendPointVO;
import com.yunlan.common.datapermission.DataPermissionCondition;
import com.yunlan.common.excel.ExcelExportUtil;
import com.yunlan.common.log.OperationLog;
import com.yunlan.common.result.PageResult;
import com.yunlan.common.result.Result;
import com.yunlan.common.util.MathUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.yunlan.analysis.engine.AnalysisEngine.dec;
import static com.yunlan.analysis.engine.AnalysisEngine.lng;

/**
 * 退款分析（dws_refund_daily + dwd_refund_detail）
 */
@RestController
@RequestMapping("/api/analysis/refunds")
public class RefundsController {

    private static final String SUMMARY_EXPR =
            "IFNULL(SUM(refund_order_count),0) AS refundOrderCount, IFNULL(SUM(full_refund_count),0) AS fullRefundCount, "
            + "IFNULL(SUM(partial_refund_count),0) AS partialRefundCount, IFNULL(SUM(refund_amount),0) AS refundAmount";

    private static final Map<String, String> RANK_DIMS = Map.of(
            "product", "product_id", "channel", "channel_id", "user", "sales_user_id", "dept", "dept_id");

    private final AnalysisEngine engine;
    private final AnalysisSupport support;
    private final DimNameService names;
    private final DetailMapper detailMapper;

    public RefundsController(AnalysisEngine engine, AnalysisSupport support,
                             DimNameService names, DetailMapper detailMapper) {
        this.engine = engine;
        this.support = support;
        this.names = names;
        this.detailMapper = detailMapper;
    }

    @PreAuthorize("@permission.hasPermission('analysis:refunds:view')")
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        Map<String, Object> m = engine.summary(StatTable.REFUND_DAILY, SUMMARY_EXPR, q, p);
        // 退款率分母（支付金额）来自销售汇总
        Map<String, Object> sales = engine.summary(StatTable.SALES_DAILY,
                "IFNULL(SUM(pay_amount),0) AS payAmount, IFNULL(SUM(sales_amount),0) AS salesAmount", q, p);
        Map<String, Object> result = new HashMap<>(m);
        result.put("avgRefundAmount", MathUtil.avg(dec(m.get("refundAmount")), lng(m.get("refundOrderCount"))));
        result.put("refundRate", MathUtil.rate(dec(m.get("refundAmount")), dec(sales.get("payAmount"))));
        result.put("impactSalesAmount", dec(m.get("refundAmount")));
        return Result.ok(result);
    }

    @PreAuthorize("@permission.hasPermission('analysis:refunds:view')")
    @GetMapping("/trend")
    public Result<List<TrendPointVO>> trend(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.trend(StatTable.REFUND_DAILY, "IFNULL(SUM(refund_amount),0)", q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:refunds:view')")
    @GetMapping("/reason-distribution")
    public Result<List<RankItemVO>> reasonDistribution(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        List<RankItemVO> items = engine.groupAgg(StatTable.REFUND_DAILY, "refund_reason_type", "refund_reason_type",
                "IFNULL(SUM(refund_amount),0)", "IFNULL(SUM(refund_order_count),0)", "refund_reason_type > 0", 20, q, p);
        return Result.ok(names.resolve(items, "refundReason"));
    }

    /** rankBy: product / channel / user / dept */
    @PreAuthorize("@permission.hasPermission('analysis:refunds:view')")
    @GetMapping("/{rankBy}-ranking")
    public Result<List<RankItemVO>> ranking(@PathVariable String rankBy, AnalysisQuery q) {
        String column = RANK_DIMS.get(rankBy);
        if (column == null) {
            return Result.fail("不支持的排行类型");
        }
        DataPermissionCondition p = support.prepare(q);
        List<RankItemVO> items = engine.groupAgg(StatTable.REFUND_DAILY, column, column,
                "IFNULL(SUM(refund_amount),0)", "IFNULL(SUM(refund_order_count),0)", column + " > 0", 20, q, p);
        String resolver = switch (rankBy) {
            case "product" -> "product";
            case "channel" -> "channel";
            case "user" -> "user";
            default -> "dept";
        };
        return Result.ok(names.resolve(items, resolver));
    }

    @PreAuthorize("@permission.hasPermission('analysis:refunds:view')")
    @GetMapping("/amount-range-distribution")
    public Result<List<RankItemVO>> amountRange(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(Distributions.fillRate(detailMapper.selectRefundAmountRange(q, p)));
    }

    @PreAuthorize("@permission.hasPermission('analysis:refunds:view')")
    @GetMapping("/list")
    public Result<PageResult<RefundDetailVO>> list(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        long total = detailMapper.countRefund(q, p);
        return Result.ok(new PageResult<>(total,
                total == 0 ? List.of() : detailMapper.selectRefundPage(q, p)));
    }

    @PreAuthorize("@permission.hasPermission('analysis:refunds:export')")
    @OperationLog(module = "退款分析", type = "EXPORT", name = "退款明细导出")
    @GetMapping("/export")
    public void export(AnalysisQuery q, HttpServletResponse response) throws IOException {
        DataPermissionCondition p = support.prepare(q);
        ExcelExportUtil.writeByCursor(response, "退款明细导出", RefundDetailVO.class,
                lastId -> detailMapper.selectRefundCursor(q, p, lastId, ExcelExportUtil.BATCH_SIZE),
                RefundDetailVO::getId);
    }
}
