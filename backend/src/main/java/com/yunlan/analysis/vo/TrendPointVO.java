package com.yunlan.analysis.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TrendPointVO {

    private String date;
    private BigDecimal value = BigDecimal.ZERO;
    private BigDecimal compareValue;
    private BigDecimal yearOnYearRate;
    private BigDecimal monthOnMonthRate;
}
