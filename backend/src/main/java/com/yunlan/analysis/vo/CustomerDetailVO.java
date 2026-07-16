package com.yunlan.analysis.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ColumnWidth(18)
public class CustomerDetailVO {

    @ExcelIgnore
    private Long id;

    @ExcelProperty("客户编号")
    @ColumnWidth(24)
    private String customerNo;

    @ExcelProperty("姓名")
    private String customerName;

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

    @ExcelProperty("客户状态")
    private Integer customerStatus;

    @ExcelProperty("客户等级")
    private Integer customerLevel;

    @ExcelProperty("是否成交")
    private Integer isDeal;

    @ExcelProperty("订单数")
    private Integer orderCount;

    @ExcelProperty("累计支付")
    private BigDecimal totalPaidAmount;

    @ExcelProperty("累计退款")
    private BigDecimal totalRefundAmount;

    @ExcelProperty("成交时间")
    @ColumnWidth(22)
    private LocalDateTime dealTime;

    @ExcelProperty("创建时间")
    @ColumnWidth(22)
    private LocalDateTime sourceCreatedTime;
}
