package com.yunlan.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_role")
public class SysRole {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String roleCode;
    private String roleName;
    private Integer roleType;
    /** 1全部，2本部门及下级，3本部门，4仅本人，5自定义 */
    private Integer dataScope;
    private Integer sortOrder;
    private Integer status;
    private String remark;
    @TableLogic
    private Integer deleted;
}
