package com.yunlan.analysis.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("dim_metric")
public class DimMetric {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String metricCode;
    private String metricName;
    private String metricCategory;
    private String metricUnit;
    private String metricDesc;
    private String calculationRule;
    private String dataSource;
    private Integer decimalPlaces;
    private Integer sortOrder;
    private Integer status;
    @TableLogic
    private Integer deleted;
}
