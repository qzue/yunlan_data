package com.yunlan.analysis.controller;

import com.yunlan.analysis.engine.AnalysisEngine;
import com.yunlan.analysis.engine.AnalysisSupport;
import com.yunlan.analysis.engine.StatTable;
import com.yunlan.analysis.mapper.DetailMapper;
import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.analysis.service.SalesService;
import com.yunlan.analysis.vo.RankItemVO;
import com.yunlan.analysis.vo.SalesDetailVO;
import com.yunlan.analysis.vo.TrendPointVO;
import com.yunlan.common.datapermission.DataPermissionCondition;
import com.yunlan.common.log.OperationLog;
import com.yunlan.common.result.PageResult;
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
 * 订单分析（dws_order_daily + dwd_order_detail）
 */
@RestController
@RequestMapping("/api/analysis/orders")
public class OrdersController {

    private static final String SUMMARY_EXPR =
            "IFNULL(SUM(order_count),0) AS orderCount, IFNULL(SUM(paid_count),0) AS paidCount, "
            + "IFNULL(SUM(unpaid_count),0) AS unpaidCount, IFNULL(SUM(cancel_count),0) AS cancelCount, "
            + "IFNULL(SUM(refund_count),0) AS refundCount, IFNULL(SUM(partial_refund_count),0) AS partialRefundCount, "
            + "IFNULL(SUM(order_amount),0) AS orderAmount, IFNULL(SUM(pay_amount),0) AS payAmount, "
            + "IFNULL(SUM(refund_amount),0) AS refundAmount, IFNULL(SUM(actual_amount),0) AS actualAmount, "
            + "IFNULL(SUM(wechat_pay_amount),0) AS wechat, IFNULL(SUM(alipay_pay_amount),0) AS alipay, "
            + "IFNULL(SUM(bank_pay_amount),0) AS bank, IFNULL(SUM(public_transfer_amount),0) AS publicTransfer, "
            + "IFNULL(SUM(cash_pay_amount),0) AS cash";

    private final AnalysisEngine engine;
    private final AnalysisSupport support;
    private final DetailMapper detailMapper;
    private final SalesService salesService;

    public OrdersController(AnalysisEngine engine, AnalysisSupport support,
                            DetailMapper detailMapper, SalesService salesService) {
        this.engine = engine;
        this.support = support;
        this.detailMapper = detailMapper;
        this.salesService = salesService;
    }

    @PreAuthorize("@permission.hasPermission('analysis:orders:view')")
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        Map<String, Object> m = engine.summary(StatTable.ORDER_DAILY, SUMMARY_EXPR, q, p);
        Map<String, Object> result = new HashMap<>(m);
        long orderCount = lng(m.get("orderCount"));
        BigDecimal payAmount = dec(m.get("payAmount"));
        long paidLike = lng(m.get("paidCount")) + lng(m.get("partialRefundCount"));
        result.put("avgOrderAmount", MathUtil.avg(dec(m.get("actualAmount")), paidLike));
        result.put("payRate", MathUtil.rate(BigDecimal.valueOf(paidLike), BigDecimal.valueOf(orderCount)));
        result.put("cancelRate", MathUtil.rate(BigDecimal.valueOf(lng(m.get("cancelCount"))), BigDecimal.valueOf(orderCount)));
        result.put("refundRate", MathUtil.rate(dec(m.get("refundAmount")), payAmount));
        return Result.ok(result);
    }

    @PreAuthorize("@permission.hasPermission('analysis:orders:view')")
    @GetMapping("/trend")
    public Result<List<TrendPointVO>> trend(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.trend(StatTable.ORDER_DAILY, "IFNULL(SUM(order_count),0)", q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:orders:view')")
    @GetMapping("/cancel-trend")
    public Result<List<TrendPointVO>> cancelTrend(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.trend(StatTable.ORDER_DAILY, "IFNULL(SUM(cancel_count),0)", q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:orders:view')")
    @GetMapping("/refund-trend")
    public Result<List<TrendPointVO>> refundTrend(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(engine.trend(StatTable.ORDER_DAILY,
                "IFNULL(SUM(refund_count),0) + IFNULL(SUM(partial_refund_count),0)", q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:orders:view')")
    @GetMapping("/status-distribution")
    public Result<List<RankItemVO>> statusDistribution(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        Map<String, Object> m = engine.summary(StatTable.ORDER_DAILY, SUMMARY_EXPR, q, p);
        return Result.ok(countItems(m, new String[][]{
                {"unpaidCount", "待支付"}, {"paidCount", "已支付"}, {"cancelCount", "已取消"},
                {"refundCount", "已全额退款"}, {"partialRefundCount", "部分退款"}}));
    }

    @PreAuthorize("@permission.hasPermission('analysis:orders:view')")
    @GetMapping("/pay-status-distribution")
    public Result<List<RankItemVO>> payStatusDistribution(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        Map<String, Object> m = engine.summary(StatTable.ORDER_DAILY, SUMMARY_EXPR, q, p);
        return Result.ok(countItems(m, new String[][]{
                {"unpaidCount", "未支付"}, {"paidCount", "已支付"},
                {"partialRefundCount", "部分退款"}, {"refundCount", "已全额退款"}}));
    }

    @PreAuthorize("@permission.hasPermission('analysis:orders:view')")
    @GetMapping("/pay-method-distribution")
    public Result<List<RankItemVO>> payMethodDistribution(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        Map<String, Object> m = engine.summary(StatTable.ORDER_DAILY, SUMMARY_EXPR, q, p);
        return Result.ok(amountItems(m, new String[][]{
                {"wechat", "微信"}, {"alipay", "支付宝"}, {"bank", "银行卡"},
                {"publicTransfer", "对公转账"}, {"cash", "现金"}}));
    }

    @PreAuthorize("@permission.hasPermission('analysis:orders:view')")
    @GetMapping("/amount-range-distribution")
    public Result<List<RankItemVO>> amountRange(AnalysisQuery q) {
        DataPermissionCondition p = support.prepare(q);
        return Result.ok(detailMapper.selectOrderAmountRange(q, p));
    }

    @PreAuthorize("@permission.hasPermission('analysis:orders:view')")
    @GetMapping("/list")
    public Result<PageResult<SalesDetailVO>> list(AnalysisQuery q) {
        // 订单明细与销售明细同源（dwd_order_detail）
        return Result.ok(salesService.list(q));
    }

    @PreAuthorize("@permission.hasPermission('analysis:orders:export')")
    @OperationLog(module = "订单分析", type = "EXPORT", name = "订单明细导出")
    @GetMapping("/export")
    public void export(AnalysisQuery q, HttpServletResponse response) throws IOException {
        salesService.export(q, response);
    }

    private List<RankItemVO> countItems(Map<String, Object> m, String[][] defs) {
        List<RankItemVO> items = new ArrayList<>();
        long total = 0;
        for (String[] def : defs) {
            total += lng(m.get(def[0]));
        }
        for (String[] def : defs) {
            RankItemVO vo = new RankItemVO();
            vo.setName(def[1]);
            vo.setValue(BigDecimal.valueOf(lng(m.get(def[0]))));
            vo.setRate(total == 0 ? BigDecimal.ZERO
                    : vo.getValue().multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(total), 2, java.math.RoundingMode.HALF_UP));
            items.add(vo);
        }
        return items;
    }

    private List<RankItemVO> amountItems(Map<String, Object> m, String[][] defs) {
        List<RankItemVO> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (String[] def : defs) {
            total = total.add(dec(m.get(def[0])));
        }
        for (String[] def : defs) {
            RankItemVO vo = new RankItemVO();
            vo.setName(def[1]);
            vo.setValue(dec(m.get(def[0])));
            vo.setRate(total.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                    : vo.getValue().multiply(BigDecimal.valueOf(100))
                        .divide(total, 2, java.math.RoundingMode.HALF_UP));
            items.add(vo);
        }
        return items;
    }
}
