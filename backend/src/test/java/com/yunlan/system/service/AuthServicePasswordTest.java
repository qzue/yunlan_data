package com.yunlan.system.service;

import com.yunlan.common.security.JwtUtil;
import com.yunlan.common.security.LoginAttemptService;
import com.yunlan.common.security.PasswordPolicy;
import com.yunlan.common.security.TokenRevocationService;
import com.yunlan.system.entity.SysUser;
import com.yunlan.system.mapper.SysLoginLogMapper;
import com.yunlan.system.mapper.SysPermissionMapper;
import com.yunlan.system.mapper.SysUserMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServicePasswordTest {

    @Test
    void changingPasswordInvalidatesExistingTokens() {
        SysUserMapper users = mock(SysUserMapper.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        PasswordPolicy policy = mock(PasswordPolicy.class);
        LoginAttemptService attempts = mock(LoginAttemptService.class);
        SysUser user = new SysUser();
        user.setId(7L);
        user.setUsername("alice");
        user.setPassword("old-hash");
        user.setStatus(1);
        user.setTokenVersion(3);
        when(users.selectById(7L)).thenReturn(user);
        when(encoder.matches("CurrentPassword!1", "old-hash")).thenReturn(true);
        when(encoder.matches("NewPassword!2026", "old-hash")).thenReturn(false);
        when(encoder.encode("NewPassword!2026")).thenReturn("new-hash");

        AuthService service = new AuthService(users, mock(SysPermissionMapper.class), encoder,
                mock(JwtUtil.class), mock(LoginUserService.class), mock(SysLoginLogMapper.class), attempts,
                mock(TokenRevocationService.class), policy);

        service.changePassword(7L, "CurrentPassword!1", "NewPassword!2026", "127.0.0.1");

        ArgumentCaptor<SysUser> saved = ArgumentCaptor.forClass(SysUser.class);
        verify(users).updateById(saved.capture());
        assertEquals("new-hash", saved.getValue().getPassword());
        assertEquals(4, saved.getValue().getTokenVersion());
        assertNotNull(saved.getValue().getPasswordUpdatedTime());
        verify(policy).validate("NewPassword!2026");
        verify(attempts).clear("alice", "127.0.0.1");
    }
}
