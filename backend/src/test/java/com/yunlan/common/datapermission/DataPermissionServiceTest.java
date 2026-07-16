package com.yunlan.common.datapermission;

import com.yunlan.common.security.LoginUser;
import com.yunlan.system.mapper.SysPermissionMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class DataPermissionServiceTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void allDataScopeBecomesExplicitFilterWhenSalesUserIsSelected() {
        authenticate(1, 1L);

        DataPermissionCondition condition = new DataPermissionService(mock(SysPermissionMapper.class))
                .build(null, 4L);

        assertFalse(condition.getAllData());
        assertEquals(List.of(4L), condition.getSalesUserIds());
    }

    @Test
    void allDataScopeRemainsUnrestrictedWithoutAFilter() {
        authenticate(1, 1L);

        DataPermissionCondition condition = new DataPermissionService(mock(SysPermissionMapper.class))
                .build(null, null);

        assertTrue(condition.getAllData());
    }

    @Test
    void ownDataScopeAlsoRestrictsDepartmentOptions() {
        authenticate(4, 7L, 3L);

        DataPermissionCondition condition = new DataPermissionService(mock(SysPermissionMapper.class))
                .build(null, null);

        assertEquals(List.of(3L), condition.getDeptIds());
        assertEquals(List.of(7L), condition.getSalesUserIds());
    }

    private void authenticate(int dataScope, Long userId) {
        authenticate(dataScope, userId, null);
    }

    private void authenticate(int dataScope, Long userId, Long deptId) {
        LoginUser user = new LoginUser();
        user.setUserId(userId);
        user.setDeptId(deptId);
        user.setDataScope(dataScope);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null));
    }
}
