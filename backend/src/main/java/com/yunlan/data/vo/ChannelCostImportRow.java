package com.yunlan.data.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

/**
 * 渠道成本导入模板行
 */
@Data
@ColumnWidth(18)
public class ChannelCostImportRow {

    @ExcelProperty("渠道名称")
    private String channelName;

    @ExcelProperty("成本日期(yyyy-MM-dd)")
    @ColumnWidth(22)
    private String costDate;

    @ExcelProperty("成本金额")
    private String costAmount;

    @ExcelProperty("曝光量")
    private String impressionCount;

    @ExcelProperty("点击量")
    private String clickCount;

    @ExcelProperty("表单数")
    private String formCount;

    @ExcelProperty("线索数")
    private String leadsCount;
}
