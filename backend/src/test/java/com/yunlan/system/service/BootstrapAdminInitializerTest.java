package com.yunlan.system.service;

import com.yunlan.system.entity.SysRole;
import com.yunlan.system.entity.SysUser;
import com.yunlan.system.mapper.SysRoleMapper;
import com.yunlan.system.mapper.SysUserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.yunlan.common.security.PasswordPolicy;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BootstrapAdminInitializerTest {

    @Test
    void emptyPasswordNeverCreatesDefaultAdmin() {
        SysUserMapper users = mock(SysUserMapper.class);
        BootstrapAdminInitializer initializer = new BootstrapAdminInitializer(
                users, mock(SysRoleMapper.class), mock(PasswordEncoder.class),
                mock(JdbcTemplate.class), new PasswordPolicy(), "admin", "");

        initializer.run(mock(ApplicationArguments.class));

        verify(users, never()).insert(any(SysUser.class));
    }

    @Test
    void explicitStrongPasswordCreatesAdminAndRoleLink() {
        SysUserMapper users = mock(SysUserMapper.class);
        SysRoleMapper roles = mock(SysRoleMapper.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        SysRole adminRole = new SysRole();
        adminRole.setId(1L);
        when(roles.selectOne(any())).thenReturn(adminRole);
        when(encoder.encode("StrongAdmin!2026")).thenReturn("encoded");
        when(users.insert(any(SysUser.class))).thenAnswer(invocation -> {
            invocation.<SysUser>getArgument(0).setId(99L);
            return 1;
        });

        BootstrapAdminInitializer initializer = new BootstrapAdminInitializer(
                users, roles, encoder, jdbc, new PasswordPolicy(), "admin", "StrongAdmin!2026");
        initializer.run(mock(ApplicationArguments.class));

        verify(jdbc).update("INSERT INTO sys_user_role (user_id, role_id) VALUES (?, ?)", 99L, 1L);
    }
}
