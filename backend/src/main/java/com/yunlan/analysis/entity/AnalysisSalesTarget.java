package com.yunlan.analysis.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("analysis_sales_target")
public class AnalysisSalesTarget {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer targetYear;
    private Integer targetMonth;
    private Long deptId;
    private String deptName;
    private Long salesUserId;
    private String salesUserName;
    private BigDecimal targetAmount;
    private Integer targetOrderCount;
    private Integer targetCustomerCount;
    private Integer status;
    private String remark;
    @TableLogic
    private Integer deleted;
}
