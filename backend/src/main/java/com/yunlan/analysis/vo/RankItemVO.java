package com.yunlan.analysis.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RankItemVO {

    private String name;
    private BigDecimal value = BigDecimal.ZERO;
    private Long count = 0L;
    private BigDecimal rate;
}
