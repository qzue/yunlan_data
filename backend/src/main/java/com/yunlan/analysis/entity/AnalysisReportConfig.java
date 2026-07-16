package com.yunlan.analysis.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("analysis_report_config")
public class AnalysisReportConfig {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String reportCode;
    private String reportName;
    private String reportType;
    private String metricCodes;
    private String dimensionCodes;
    private Integer isSystem;
    private Integer status;
    private String remark;
    @TableLogic
    private Integer deleted;
}
