package com.yunlan.data.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("data_import_error")
public class DataImportError {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long taskId;
    private Integer rowNum;
    private String columnName;
    /** REQUIRED必填/FORMAT格式/DUPLICATE重复/REF_MISSING维度缺失/RANGE数值范围 */
    private String errorType;
    private String errorMessage;
    private String rawData;
    @TableLogic
    private Integer deleted;
}
