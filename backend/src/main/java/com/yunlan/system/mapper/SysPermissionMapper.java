package com.yunlan.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunlan.system.entity.SysPermission;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface SysPermissionMapper extends BaseMapper<SysPermission> {

    @Select("SELECT DISTINCT p.permission_code FROM sys_permission p "
            + "JOIN sys_role_permission rp ON p.id = rp.permission_id "
            + "JOIN sys_role r ON rp.role_id = r.id AND r.status = 1 AND r.deleted = 0 "
            + "JOIN sys_user_role ur ON r.id = ur.role_id "
            + "WHERE ur.user_id = #{userId} AND p.status = 1 AND p.deleted = 0")
    Set<String> selectPermissionCodesByUserId(@Param("userId") Long userId);

    @Select("SELECT DISTINCT p.* FROM sys_permission p "
            + "JOIN sys_role_permission rp ON p.id = rp.permission_id "
            + "JOIN sys_role r ON rp.role_id = r.id AND r.status = 1 AND r.deleted = 0 "
            + "JOIN sys_user_role ur ON r.id = ur.role_id "
            + "WHERE ur.user_id = #{userId} AND p.permission_type IN ('DIR', 'MENU') "
            + "AND p.visible = 1 AND p.status = 1 AND p.deleted = 0 "
            + "ORDER BY p.sort_order")
    List<SysPermission> selectMenusByUserId(@Param("userId") Long userId);

    @Select("SELECT r.role_code AS roleCode, r.data_scope AS dataScope FROM sys_role r "
            + "JOIN sys_user_role ur ON r.id = ur.role_id "
            + "WHERE ur.user_id = #{userId} AND r.status = 1 AND r.deleted = 0")
    List<Map<String, Object>> selectRolesByUserId(@Param("userId") Long userId);

    @Select("SELECT DISTINCT rd.dept_id FROM sys_role_dept rd "
            + "JOIN sys_role r ON rd.role_id = r.id AND r.data_scope = 5 AND r.status = 1 AND r.deleted = 0 "
            + "JOIN sys_user_role ur ON r.id = ur.role_id "
            + "JOIN sys_dept d ON rd.dept_id = d.id AND d.status = 1 AND d.deleted = 0 "
            + "WHERE ur.user_id = #{userId}")
    List<Long> selectCustomDeptIdsByUserId(@Param("userId") Long userId);

    @Select("SELECT id FROM sys_dept WHERE deleted = 0 AND status = 1 "
            + "AND (id = #{deptId} OR FIND_IN_SET(#{deptId}, ancestors))")
    List<Long> selectDeptAndChildrenIds(@Param("deptId") Long deptId);
}
