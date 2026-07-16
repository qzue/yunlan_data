package com.yunlan.common.datapermission;

import lombok.Data;

import java.util.List;

/**
 * 统一数据权限条件，所有分析 Mapper 必须接收本对象。
 * salesUserIds 与 deptIds 同时存在时是 AND 关系（防止跨部门指定 salesUserId 越权）。
 */
@Data
public class DataPermissionCondition {

    private Boolean allData = false;
    private Long userId;
    private List<Long> deptIds;
    private List<Long> salesUserIds;
    private Integer dataScope;

    public static DataPermissionCondition all(Long userId) {
        DataPermissionCondition c = new DataPermissionCondition();
        c.setAllData(true);
        c.setUserId(userId);
        c.setDataScope(1);
        return c;
    }
}
