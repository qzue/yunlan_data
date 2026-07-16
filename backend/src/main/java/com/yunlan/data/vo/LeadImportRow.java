package com.yunlan.data.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

/**
 * 线索导入模板行（中文表头即导入模板表头）
 */
@Data
@ColumnWidth(18)
public class LeadImportRow {

    @ExcelProperty("姓名")
    private String leadName;

    @ExcelProperty("手机号")
    private String phone;

    @ExcelProperty("渠道名称")
    private String channelName;

    @ExcelProperty("意向课程")
    @ColumnWidth(24)
    private String productName;

    @ExcelProperty("省份")
    private String province;

    @ExcelProperty("城市")
    private String city;

    @ExcelProperty("意向等级(高/中/低/无)")
    private String intentionLevel;

    @ExcelProperty("是否有效(是/否)")
    private String isValid;

    @ExcelProperty("首次响应分钟")
    private String firstContactMinutes;

    @ExcelProperty("线索时间(yyyy-MM-dd HH:mm:ss)")
    @ColumnWidth(26)
    private String sourceCreatedTime;
}
