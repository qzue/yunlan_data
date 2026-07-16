package com.yunlan.analysis.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FunnelStageVO {

    private String name;
    private Long value;
    /** 相对第一层的转化率（百分比，两位小数） */
    private BigDecimal rate;
}
