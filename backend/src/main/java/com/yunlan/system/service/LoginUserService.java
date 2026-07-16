package com.yunlan.system.service;

import com.yunlan.common.security.LoginUser;
import com.yunlan.system.entity.SysUser;
import com.yunlan.system.mapper.SysPermissionMapper;
import com.yunlan.system.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 构建登录用户上下文：角色、权限码、数据权限范围
 */
@Service
public class LoginUserService {

    private final SysUserMapper userMapper;
    private final SysPermissionMapper permissionMapper;

    public LoginUserService(SysUserMapper userMapper, SysPermissionMapper permissionMapper) {
        this.userMapper = userMapper;
        this.permissionMapper = permissionMapper;
    }

    public LoginUser loadByUserId(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            return null;
        }
        return build(user);
    }

    public LoginUser build(SysUser user) {
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setRealName(user.getRealName());
        loginUser.setDeptId(user.getDeptId());
        loginUser.setTokenVersion(user.getTokenVersion() == null ? 0 : user.getTokenVersion());

        List<Map<String, Object>> roles = permissionMapper.selectRolesByUserId(user.getId());
        Set<String> roleCodes = new HashSet<>();
        // data_scope 数值越小权限越宽，取用户所有角色中最宽的一个
        int dataScope = 5;
        for (Map<String, Object> role : roles) {
            roleCodes.add(String.valueOf(role.get("roleCode")));
            int scope = Integer.parseInt(String.valueOf(role.get("dataScope")));
            if (scope >= 1 && scope <= 5 && scope < dataScope) {
                dataScope = scope;
            }
        }
        loginUser.setRoles(roleCodes);
        loginUser.setDataScope(dataScope);
        loginUser.setPermissions(permissionMapper.selectPermissionCodesByUserId(user.getId()));
        if (dataScope == 5) {
            loginUser.setCustomDeptIds(permissionMapper.selectCustomDeptIdsByUserId(user.getId()));
        }
        return loginUser;
    }
}
