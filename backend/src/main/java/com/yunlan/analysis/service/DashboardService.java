package com.yunlan.analysis.service;

import com.yunlan.analysis.mapper.DashboardMapper;
import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.analysis.vo.DashboardSummaryVO;
import com.yunlan.analysis.vo.FunnelStageVO;
import com.yunlan.analysis.vo.RankItemVO;
import com.yunlan.analysis.vo.TrendPointVO;
import com.yunlan.common.cache.AnalysisCacheService;
import com.yunlan.common.datapermission.DataPermissionCondition;
import com.yunlan.common.datapermission.DataPermissionService;
import com.yunlan.common.util.MathUtil;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final DashboardMapper dashboardMapper;
    private final DataPermissionService dataPermissionService;
    private final AnalysisCacheService cacheService;

    public DashboardService(DashboardMapper dashboardMapper,
                            DataPermissionService dataPermissionService,
                            AnalysisCacheService cacheService) {
        this.dashboardMapper = dashboardMapper;
        this.dataPermissionService = dataPermissionService;
        this.cacheService = cacheService;
    }

    public DashboardSummaryVO summary(AnalysisQuery q) {
        q.normalize();
        DataPermissionCondition p = dataPermissionService.build(q.getDeptId(), q.getSalesUserId());
        return cacheService.getOrLoad("dashboard", "summary", p, q, DashboardSummaryVO.class,
                Duration.ofMinutes(10), () -> loadSummary(q, p));
    }

    private DashboardSummaryVO loadSummary(AnalysisQuery q, DataPermissionCondition p) {
        DashboardSummaryVO vo = new DashboardSummaryVO();

        Map<String, Object> sales = dashboardMapper.selectSalesSummary(q, p);
        BigDecimal salesAmount = dec(sales, "salesAmount");
        BigDecimal payAmount = dec(sales, "payAmount");
        BigDecimal refundAmount = dec(sales, "refundAmount");
        vo.setSalesAmount(salesAmount);
        vo.setActualAmount(dec(sales, "actualAmount"));
        vo.setRefundAmount(refundAmount);
        vo.setOrderCount(lng(sales, "orderCount"));
        vo.setPaidOrderCount(lng(sales, "paidOrderCount"));
        vo.setAvgOrderAmount(MathUtil.avg(vo.getActualAmount(), vo.getPaidOrderCount()));
        vo.setRefundRate(MathUtil.rate(refundAmount, payAmount));

        Map<String, Object> lead = dashboardMapper.selectLeadSummary(q, p);
        vo.setLeadCount(lng(lead, "leadCount"));
        vo.setValidLeadCount(lng(lead, "validLeadCount"));
        vo.setLeadConvertRate(MathUtil.rate(
                BigDecimal.valueOf(lng(lead, "convertedLeadCount")),
                BigDecimal.valueOf(vo.getValidLeadCount())));

        Map<String, Object> customer = dashboardMapper.selectCustomerSummary(q, p);
        vo.setNewCustomerCount(lng(customer, "newCustomerCount"));
        vo.setDealCustomerCount(lng(customer, "dealCustomerCount"));
        vo.setCustomerDealRate(MathUtil.rate(
                BigDecimal.valueOf(vo.getDealCustomerCount()),
                BigDecimal.valueOf(vo.getNewCustomerCount())));

        // 渠道成本为公司级指标，仅全部数据权限展示，避免个人视角出现无意义 ROI
        if (Boolean.TRUE.equals(p.getAllData())) {
            Map<String, Object> cost = dashboardMapper.selectCostSummary(q);
            BigDecimal costAmount = dec(cost, "costAmount");
            vo.setChannelCostAmount(costAmount);
            vo.setLeadCost(MathUtil.avg(costAmount, vo.getLeadCount()));
            vo.setDealCost(MathUtil.avg(costAmount, vo.getDealCustomerCount()));
            vo.setRoi(MathUtil.rate(vo.getActualAmount(), costAmount));
        }

        if (Boolean.TRUE.equals(q.getIncludeCompare())) {
            long days = ChronoUnit.DAYS.between(q.getStartDate(), q.getEndDate()) + 1;
            vo.setMonthOnMonthRate(MathUtil.growthRate(salesAmount,
                    periodSales(q, p, q.getStartDate().minusDays(days), q.getEndDate().minusDays(days))));
            vo.setYearOnYearRate(MathUtil.growthRate(salesAmount,
                    periodSales(q, p, q.getStartDate().minusYears(1), q.getEndDate().minusYears(1))));
        }
        return vo;
    }

    private BigDecimal periodSales(AnalysisQuery base, DataPermissionCondition p,
                                   LocalDate start, LocalDate end) {
        AnalysisQuery q = new AnalysisQuery();
        q.setStartDate(start);
        q.setEndDate(end);
        q.setChannelId(base.getChannelId());
        q.setProductId(base.getProductId());
        q.normalize();
        return dec(dashboardMapper.selectSalesSummary(q, p), "salesAmount");
    }

    public List<TrendPointVO> trend(AnalysisQuery q, String type) {
        q.normalize();
        DataPermissionCondition p = dataPermissionService.build(q.getDeptId(), q.getSalesUserId());
        return switch (type) {
            case "order" -> dashboardMapper.selectOrderTrend(q, p);
            case "lead" -> dashboardMapper.selectLeadTrend(q, p);
            case "customer" -> dashboardMapper.selectCustomerTrend(q, p);
            default -> dashboardMapper.selectSalesTrend(q, p);
        };
    }

    public List<RankItemVO> ranking(AnalysisQuery q, String rankBy) {
        q.normalize();
        DataPermissionCondition p = dataPermissionService.build(q.getDeptId(), q.getSalesUserId());
        return dashboardMapper.selectRanking(q, p, rankBy, 10);
    }

    public List<FunnelStageVO> funnel(AnalysisQuery q) {
        q.normalize();
        DataPermissionCondition p = dataPermissionService.build(q.getDeptId(), q.getSalesUserId());
        Map<String, Object> m = dashboardMapper.selectFunnelSummary(q, p);
        List<FunnelStageVO> stages = new ArrayList<>();
        long base = lng(m, "leadCount");
        stages.add(stage("新增线索", lng(m, "leadCount"), base));
        stages.add(stage("有效线索", lng(m, "validLeadCount"), base));
        stages.add(stage("客户", lng(m, "customerCount"), base));
        stages.add(stage("成交客户", lng(m, "dealCustomerCount"), base));
        stages.add(stage("订单", lng(m, "orderCount"), base));
        stages.add(stage("支付订单", lng(m, "paidOrderCount"), base));
        return stages;
    }

    private FunnelStageVO stage(String name, long value, long base) {
        BigDecimal rate = base == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(value * 100.0 / base).setScale(2, RoundingMode.HALF_UP);
        return new FunnelStageVO(name, value, rate);
    }

    private BigDecimal dec(Map<String, Object> m, String key) {
        Object v = m == null ? null : m.get(key);
        return v == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(v));
    }

    private long lng(Map<String, Object> m, String key) {
        Object v = m == null ? null : m.get(key);
        return v == null ? 0L : Long.parseLong(String.valueOf(v));
    }
}
