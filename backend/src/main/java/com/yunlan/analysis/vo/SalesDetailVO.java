package com.yunlan.analysis.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 销售明细（列表与 Excel 导出共用；phone 列按权限返回完整或脱敏值）
 */
@Data
@ColumnWidth(18)
public class SalesDetailVO {

    @ExcelIgnore
    private Long id;

    @ExcelProperty("订单编号")
    @ColumnWidth(24)
    private String orderNo;

    @ExcelProperty("客户姓名")
    private String customerName;

    @ExcelProperty("手机号")
    private String phone;

    @ExcelProperty("渠道")
    private String channelName;

    @ExcelProperty("课程产品")
    @ColumnWidth(24)
    private String productName;

    @ExcelProperty("销售人员")
    private String salesUserName;

    @ExcelProperty("部门")
    private String deptName;

    @ExcelProperty("订单金额")
    private BigDecimal orderAmount;

    @ExcelProperty("优惠金额")
    private BigDecimal discountAmount;

    @ExcelProperty("支付金额")
    private BigDecimal payAmount;

    @ExcelProperty("退款金额")
    private BigDecimal refundAmount;

    @ExcelProperty("实收金额")
    private BigDecimal actualAmount;

    @ExcelProperty("订单状态")
    private Integer orderStatus;

    @ExcelProperty("支付状态")
    private Integer payStatus;

    @ExcelProperty("支付方式")
    private Integer payMethod;

    @ExcelProperty("下单时间")
    @ColumnWidth(22)
    private LocalDateTime orderTime;

    @ExcelProperty("支付时间")
    @ColumnWidth(22)
    private LocalDateTime payTime;

    @ExcelProperty("退款时间")
    @ColumnWidth(22)
    private LocalDateTime refundTime;
}
