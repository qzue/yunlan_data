package com.yunlan.system.service;

import com.yunlan.system.entity.SysUser;
import com.yunlan.system.mapper.SysPermissionMapper;
import com.yunlan.system.mapper.SysUserMapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LoginUserServiceTest {

    @Test
    void customDepartmentScopeIsRetainedAndDepartmentsAreLoaded() {
        SysPermissionMapper permissionMapper = mock(SysPermissionMapper.class);
        when(permissionMapper.selectRolesByUserId(8L))
                .thenReturn(List.of(Map.of("roleCode", "CUSTOM", "dataScope", 5)));
        when(permissionMapper.selectPermissionCodesByUserId(8L)).thenReturn(Set.of("analysis:sales:view"));
        when(permissionMapper.selectCustomDeptIdsByUserId(8L)).thenReturn(List.of(21L, 22L));

        SysUser user = new SysUser();
        user.setId(8L);
        user.setUsername("custom");
        user.setDeptId(21L);

        var loginUser = new LoginUserService(mock(SysUserMapper.class), permissionMapper).build(user);

        assertEquals(5, loginUser.getDataScope());
        assertEquals(List.of(21L, 22L), loginUser.getCustomDeptIds());
    }
}
