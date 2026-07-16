package com.yunlan.data.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("data_job_log")
public class DataJobLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String jobName;
    private String jobType;
    private LocalDate businessDate;
    /** 1定时调度，2手动触发，3导入触发 */
    private Integer triggerType;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    /** 0运行中，1成功，2失败 */
    private Integer status;
    private Integer successCount;
    private Integer failCount;
    private String errorMessage;
    private Long operatorId;
    @TableLogic
    private Integer deleted;
}
