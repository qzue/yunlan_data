package com.yunlan.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_operation_log")
public class SysOperationLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String moduleName;
    private String operationType;
    private String operationName;
    private String requestMethod;
    private String requestUri;
    private String requestParams;
    private Integer responseCode;
    private String responseMessage;
    private Long operatorId;
    private String operatorName;
    private String operatorIp;
    private Long costTime;
    private Integer status;
    private String errorMessage;
    private LocalDateTime createdTime;
}
