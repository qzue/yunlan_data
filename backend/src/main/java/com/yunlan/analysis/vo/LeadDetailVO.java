package com.yunlan.analysis.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@ColumnWidth(18)
public class LeadDetailVO {

    @ExcelIgnore
    private Long id;

    @ExcelProperty("线索编号")
    @ColumnWidth(24)
    private String leadNo;

    @ExcelProperty("姓名")
    private String leadName;

    @ExcelProperty("手机号")
    private String phone;

    @ExcelProperty("渠道")
    private String channelName;

    @ExcelProperty("意向课程")
    @ColumnWidth(24)
    private String productName;

    @ExcelProperty("销售人员")
    private String salesUserName;

    @ExcelProperty("部门")
    private String deptName;

    @ExcelProperty("省份")
    private String province;

    @ExcelProperty("城市")
    private String city;

    @ExcelProperty("线索状态")
    private Integer leadStatus;

    @ExcelProperty("意向等级")
    private String intentionLevel;

    @ExcelProperty("是否有效")
    private Integer isValid;

    @ExcelProperty("是否转客户")
    private Integer isConverted;

    @ExcelProperty("首次响应(分钟)")
    private Integer firstContactMinutes;

    @ExcelProperty("创建时间")
    @ColumnWidth(22)
    private LocalDateTime sourceCreatedTime;
}
