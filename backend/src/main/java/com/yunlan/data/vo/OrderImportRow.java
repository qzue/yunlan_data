package com.yunlan.data.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

/**
 * 订单导入模板行
 */
@Data
@ColumnWidth(18)
public class OrderImportRow {

    @ExcelProperty("订单编号")
    @ColumnWidth(24)
    private String orderNo;

    @ExcelProperty("客户姓名")
    private String customerName;

    @ExcelProperty("手机号")
    private String phone;

    @ExcelProperty("渠道名称")
    private String channelName;

    @ExcelProperty("课程产品")
    @ColumnWidth(24)
    private String productName;

    @ExcelProperty("省份")
    private String province;

    @ExcelProperty("城市")
    private String city;

    @ExcelProperty("订单金额")
    private String orderAmount;

    @ExcelProperty("支付金额")
    private String payAmount;

    @ExcelProperty("退款金额")
    private String refundAmount;

    @ExcelProperty("订单状态(待支付/已支付/已取消/已全额退款/部分退款)")
    @ColumnWidth(30)
    private String orderStatus;

    @ExcelProperty("支付方式(微信/支付宝/银行卡/对公转账/现金)")
    @ColumnWidth(28)
    private String payMethod;

    @ExcelProperty("下单时间(yyyy-MM-dd HH:mm:ss)")
    @ColumnWidth(26)
    private String orderTime;

    @ExcelProperty("支付时间(yyyy-MM-dd HH:mm:ss)")
    @ColumnWidth(26)
    private String payTime;
}
