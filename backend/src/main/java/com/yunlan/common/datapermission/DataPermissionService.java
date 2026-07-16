package com.yunlan.common.datapermission;

import com.yunlan.common.security.LoginUser;
import com.yunlan.common.security.SecurityUtil;
import com.yunlan.system.mapper.SysPermissionMapper;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 数据权限构建：
 * 1. 按登录用户角色 data_scope 生成基础范围
 * 2. 与查询参数中的 deptId / salesUserId 取交集，越权参数直接置为空集（返回空数据）
 */
@Service
public class DataPermissionService {

    private static final List<Long> IMPOSSIBLE = Collections.singletonList(-1L);

    private final SysPermissionMapper permissionMapper;

    public DataPermissionService(SysPermissionMapper permissionMapper) {
        this.permissionMapper = permissionMapper;
    }

    /**
     * @param queryDeptId      查询参数指定的部门（可为 null）
     * @param querySalesUserId 查询参数指定的销售（可为 null）
     */
    public DataPermissionCondition build(Long queryDeptId, Long querySalesUserId) {
        LoginUser user = SecurityUtil.getLoginUser();
        DataPermissionCondition c = new DataPermissionCondition();
        c.setUserId(user.getUserId());
        c.setDataScope(user.getDataScope());

        switch (user.getDataScope()) {
            case 1 -> c.setAllData(true);
            case 2 -> c.setDeptIds(permissionMapper.selectDeptAndChildrenIds(user.getDeptId()));
            case 3 -> c.setDeptIds(Collections.singletonList(user.getDeptId()));
            case 4 -> {
                c.setDeptIds(user.getDeptId() == null
                        ? IMPOSSIBLE : Collections.singletonList(user.getDeptId()));
                c.setSalesUserIds(Collections.singletonList(user.getUserId()));
            }
            case 5 -> c.setDeptIds(user.getCustomDeptIds() == null || user.getCustomDeptIds().isEmpty()
                    ? IMPOSSIBLE : user.getCustomDeptIds());
            default -> c.setSalesUserIds(IMPOSSIBLE);
        }

        // 部门参数与权限取交集
        if (queryDeptId != null) {
            if (c.getAllData() != null && c.getAllData()) {
                c.setAllData(false);
                c.setDeptIds(Collections.singletonList(queryDeptId));
            } else if (c.getDeptIds() != null) {
                c.setDeptIds(c.getDeptIds().contains(queryDeptId)
                        ? Collections.singletonList(queryDeptId) : IMPOSSIBLE);
            }
            // scope=4（仅本人）同样与本人部门取交集，越权部门参数返回空数据
        }

        // 销售参数：仅本人范围强制锁定为自己；其余范围作为附加 AND 条件
        if (user.getDataScope() == 4) {
            c.setSalesUserIds(Collections.singletonList(user.getUserId()));
        } else if (querySalesUserId != null) {
            // allData=true 会让 Mapper 跳过整个权限过滤片段；指定销售后必须切换为
            // 显式过滤模式，否则管理员/全量角色的 salesUserId 条件会被静默忽略。
            if (Boolean.TRUE.equals(c.getAllData())) {
                c.setAllData(false);
            }
            c.setSalesUserIds(Collections.singletonList(querySalesUserId));
        }
        return c;
    }
}
