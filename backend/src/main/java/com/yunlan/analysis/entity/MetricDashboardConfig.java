package com.yunlan.analysis.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("dim_metric_dashboard_config")
public class MetricDashboardConfig {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String dashboardCode;
    private String metricCode;
    private String roleCode;
    private Integer showCompare;
    private Integer sortOrder;
    private Integer status;
    @TableLogic
    private Integer deleted;
}
