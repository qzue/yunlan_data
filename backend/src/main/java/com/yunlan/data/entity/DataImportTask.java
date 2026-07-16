package com.yunlan.data.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("data_import_task")
public class DataImportTask {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String taskNo;
    private String importType;
    private String fileName;
    private String fileUrl;
    private Integer totalCount;
    private Integer successCount;
    private Integer failCount;
    private Integer duplicateCount;
    /** 0待处理，1处理中，2成功，3部分失败，4失败 */
    private Integer status;
    private String errorFileUrl;
    private Long operatorId;
    private String operatorName;
    private LocalDateTime startedTime;
    private LocalDateTime finishedTime;
    private String errorMessage;
    private Integer summaryRefreshed;
    @TableLogic
    private Integer deleted;
}
