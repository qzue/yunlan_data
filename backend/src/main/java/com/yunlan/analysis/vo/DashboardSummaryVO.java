package com.yunlan.analysis.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 经营总览核心指标
 */
@Data
public class DashboardSummaryVO {

    private BigDecimal salesAmount = BigDecimal.ZERO;
    private BigDecimal actualAmount = BigDecimal.ZERO;
    private BigDecimal refundAmount = BigDecimal.ZERO;
    private Long orderCount = 0L;
    private Long paidOrderCount = 0L;
    private Long leadCount = 0L;
    private Long validLeadCount = 0L;
    private Long newCustomerCount = 0L;
    private Long dealCustomerCount = 0L;
    private BigDecimal avgOrderAmount = BigDecimal.ZERO;
    private BigDecimal refundRate = BigDecimal.ZERO;
    private BigDecimal leadConvertRate = BigDecimal.ZERO;
    private BigDecimal customerDealRate = BigDecimal.ZERO;
    private BigDecimal channelCostAmount = BigDecimal.ZERO;
    private BigDecimal leadCost = BigDecimal.ZERO;
    private BigDecimal dealCost = BigDecimal.ZERO;
    private BigDecimal roi = BigDecimal.ZERO;
    /** 同比/环比（includeCompare=true 时计算，按销售额） */
    private BigDecimal yearOnYearRate = BigDecimal.ZERO;
    private BigDecimal monthOnMonthRate = BigDecimal.ZERO;
}
