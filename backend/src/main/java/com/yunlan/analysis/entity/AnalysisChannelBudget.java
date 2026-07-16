package com.yunlan.analysis.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("analysis_channel_budget")
public class AnalysisChannelBudget {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer budgetYear;
    private Integer budgetMonth;
    private Long channelId;
    private String channelName;
    private BigDecimal budgetAmount;
    private Integer expectedLeadCount;
    private Integer expectedCustomerCount;
    private BigDecimal expectedSalesAmount;
    private Integer status;
    private String remark;
    @TableLogic
    private Integer deleted;
}
