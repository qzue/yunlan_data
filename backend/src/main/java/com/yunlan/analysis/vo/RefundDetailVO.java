package com.yunlan.analysis.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ColumnWidth(18)
public class RefundDetailVO {

    @ExcelIgnore
    private Long id;

    @ExcelProperty("退款单号")
    @ColumnWidth(24)
    private String refundNo;

    @ExcelProperty("订单编号")
    @ColumnWidth(24)
    private String orderNo;

    @ExcelProperty("客户编号")
    @ColumnWidth(22)
    private String customerNo;

    @ExcelProperty("渠道")
    private String channelName;

    @ExcelProperty("课程产品")
    @ColumnWidth(24)
    private String productName;

    @ExcelProperty("销售人员")
    private String salesUserName;

    @ExcelProperty("部门")
    private String deptName;

    @ExcelProperty("退款金额")
    private BigDecimal refundAmount;

    @ExcelProperty("退款类型")
    private Integer refundType;

    @ExcelProperty("退款原因分类")
    private Integer refundReasonType;

    @ExcelProperty("退款原因")
    @ColumnWidth(30)
    private String refundReason;

    @ExcelProperty("退款状态")
    private Integer refundStatus;

    @ExcelProperty("退款时间")
    @ColumnWidth(22)
    private LocalDateTime refundTime;
}
