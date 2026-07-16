package com.yunlan.analysis.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("analysis_report_task")
public class AnalysisReportTask {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String taskNo;
    private Long reportId;
    private String reportName;
    private LocalDate bizDateStart;
    private LocalDate bizDateEnd;
    private String fileName;
    private String fileUrl;
    private String fileType;
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime finishTime;
    private String errorMessage;
    private Integer downloadCount;
    private Long createdBy;
    @TableLogic
    private Integer deleted;
}
