package com.yunlan.analysis.engine;

import com.yunlan.analysis.query.AnalysisQuery;
import com.yunlan.common.datapermission.DataPermissionCondition;
import com.yunlan.common.datapermission.DataPermissionService;
import org.springframework.stereotype.Component;

/**
 * 分析接口公共入口：参数标准化 + 数据权限构建
 */
@Component
public class AnalysisSupport {

    private final DataPermissionService dataPermissionService;

    public AnalysisSupport(DataPermissionService dataPermissionService) {
        this.dataPermissionService = dataPermissionService;
    }

    public DataPermissionCondition prepare(AnalysisQuery q) {
        q.normalize();
        return dataPermissionService.build(q.getDeptId(), q.getSalesUserId());
    }
}
