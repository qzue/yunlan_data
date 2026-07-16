package com.yunlan.system.controller;

import com.yunlan.common.exception.BusinessException;
import com.yunlan.common.security.PasswordPolicy;
import com.yunlan.system.entity.SysDept;
import com.yunlan.system.entity.SysRole;
import com.yunlan.system.entity.SysUser;
import com.yunlan.system.mapper.SysDeptMapper;
import com.yunlan.system.mapper.SysLoginLogMapper;
import com.yunlan.system.mapper.SysOperationLogMapper;
import com.yunlan.system.mapper.SysPermissionMapper;
import com.yunlan.system.mapper.SysRoleMapper;
import com.yunlan.system.mapper.SysUserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SystemAdminControllerTest {

    @Mock
    private SysUserMapper userMapper;
    @Mock
    private SysRoleMapper roleMapper;
    @Mock
    private SysDeptMapper deptMapper;
    @Mock
    private SysPermissionMapper permissionMapper;
    @Mock
    private SysOperationLogMapper operationLogMapper;
    @Mock
    private SysLoginLogMapper loginLogMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JdbcTemplate jdbcTemplate;
    @Mock
    private PasswordPolicy passwordPolicy;
    @InjectMocks
    private SystemAdminController controller;

    @Test
    void updateDeptRejectsMovingNodeBelowItsDescendant() {
        SysDept existing = dept(2L, 1L, "0,1");
        SysDept descendant = dept(3L, 2L, "0,1,2");
        when(deptMapper.selectById(2L)).thenReturn(existing);
        when(deptMapper.selectById(3L)).thenReturn(descendant);

        SysDept request = dept(null, 3L, null);

        assertThrows(BusinessException.class, () -> controller.updateDept(2L, request));
        verify(deptMapper, never()).updateById(any(SysDept.class));
    }

    @Test
    void updateDeptRewritesDescendantAncestorPaths() {
        SysDept existing = dept(2L, 1L, "0,1");
        SysDept newParent = dept(4L, 0L, "0");
        SysDept descendant = dept(3L, 2L, "0,1,2");
        when(deptMapper.selectById(2L)).thenReturn(existing);
        when(deptMapper.selectById(4L)).thenReturn(newParent);
        when(deptMapper.selectList(any())).thenReturn(List.of(descendant));

        SysDept request = dept(null, 4L, null);
        controller.updateDept(2L, request);

        ArgumentCaptor<SysDept> updates = ArgumentCaptor.forClass(SysDept.class);
        verify(deptMapper, org.mockito.Mockito.times(2)).updateById(updates.capture());
        assertEquals("0,4", updates.getAllValues().get(0).getAncestors());
        assertEquals("0,4,2", updates.getAllValues().get(1).getAncestors());
    }

    @Test
    void updateRoleRejectsBuiltInRoleMutation() {
        SysRole builtIn = role(1L, 1);
        when(roleMapper.selectById(1L)).thenReturn(builtIn);

        assertThrows(BusinessException.class, () -> controller.updateRole(1L, role(null, 2)));

        verify(roleMapper, never()).updateById(any(SysRole.class));
    }

    @Test
    void saveRolePermissionsRejectsBuiltInRoleMutation() {
        SysRole builtIn = role(1L, 1);
        when(roleMapper.selectById(1L)).thenReturn(builtIn);
        SystemAdminController.RolePermissionRequest request =
                new SystemAdminController.RolePermissionRequest();
        request.setPermissionIds(List.of(10001L));

        assertThrows(BusinessException.class,
                () -> controller.saveRolePermissions(1L, request));

        verify(permissionMapper, never()).selectBatchIds(any());
    }

    @Test
    void disablingAdminLocksRoleBeforeCountingRemainingAdmins() {
        SysUser existing = new SysUser();
        existing.setId(2L);
        when(userMapper.selectById(2L)).thenReturn(existing);
        when(jdbcTemplate.queryForObject(contains("ur.user_id = ?"), eq(Long.class), eq(2L)))
                .thenReturn(1L);
        when(jdbcTemplate.queryForObject(contains("FOR UPDATE"), eq(Long.class))).thenReturn(1L);
        when(jdbcTemplate.queryForObject(contains("COUNT(DISTINCT u.id)"), eq(Long.class)))
                .thenReturn(2L);
        SystemAdminController.UserRequest request = new SystemAdminController.UserRequest();
        request.setRealName("管理员");
        request.setStatus(0);

        controller.updateUser(2L, request);

        InOrder order = inOrder(jdbcTemplate);
        order.verify(jdbcTemplate).queryForObject(contains("FOR UPDATE"), eq(Long.class));
        order.verify(jdbcTemplate).queryForObject(contains("COUNT(DISTINCT u.id)"), eq(Long.class));
    }

    @Test
    void userListFieldsAreMaskedWithoutSensitivePermission() {
        SysUser user = new SysUser();
        user.setPassword("encoded-password");
        user.setPhone("13812345678");
        user.setEmail("alice@example.com");

        SystemAdminController.maskUserSensitiveFields(List.of(user), false);

        assertNull(user.getPassword());
        assertEquals("138****5678", user.getPhone());
        assertEquals("a***@example.com", user.getEmail());
    }

    @Test
    void userListFieldsStayVisibleWithSensitivePermission() {
        SysUser user = new SysUser();
        user.setPassword("encoded-password");
        user.setPhone("13812345678");
        user.setEmail("alice@example.com");

        SystemAdminController.maskUserSensitiveFields(List.of(user), true);

        assertNull(user.getPassword());
        assertEquals("13812345678", user.getPhone());
        assertEquals("alice@example.com", user.getEmail());
    }

    @Test
    void roleMutationsRequireAdminRole() throws Exception {
        assertAdminGuard("createRole", SysRole.class);
        assertAdminGuard("updateRole", Long.class, SysRole.class);
        assertAdminGuard("deleteRole", Long.class);
        assertAdminGuard("saveRolePermissions", Long.class,
                SystemAdminController.RolePermissionRequest.class);
    }

    @Test
    void createUserRejectsMissingRealNameBeforeInsert() {
        SystemAdminController.UserRequest request = new SystemAdminController.UserRequest();
        request.setUsername("valid-user");
        request.setPassword("StrongPassword1!");

        assertThrows(BusinessException.class, () -> controller.createUser(request));
        verify(userMapper, never()).insert(any(SysUser.class));
    }

    @Test
    void createUserRejectsInvalidContactFieldsBeforeInsert() {
        SystemAdminController.UserRequest request = new SystemAdminController.UserRequest();
        request.setUsername("valid-user");
        request.setPassword("StrongPassword1!");
        request.setRealName("测试用户");
        request.setPhone("123");

        assertThrows(BusinessException.class, () -> controller.createUser(request));
        verify(userMapper, never()).insert(any(SysUser.class));
    }

    private static void assertAdminGuard(String methodName, Class<?>... parameterTypes) throws Exception {
        Method method = SystemAdminController.class.getMethod(methodName, parameterTypes);
        PreAuthorize annotation = method.getAnnotation(PreAuthorize.class);
        assertEquals("hasRole('ADMIN') and @permission.hasPermission('system:role:edit')",
                annotation.value());
    }

    private static SysDept dept(Long id, Long parentId, String ancestors) {
        SysDept dept = new SysDept();
        dept.setId(id);
        dept.setParentId(parentId);
        dept.setAncestors(ancestors);
        dept.setDeptCode("D" + (id == null ? "NEW" : id));
        dept.setDeptName("部门");
        return dept;
    }

    private static SysRole role(Long id, int roleType) {
        SysRole role = new SysRole();
        role.setId(id);
        role.setRoleType(roleType);
        role.setRoleCode("ROLE_" + (id == null ? "NEW" : id));
        role.setRoleName("角色");
        role.setDataScope(4);
        role.setStatus(1);
        return role;
    }
}
