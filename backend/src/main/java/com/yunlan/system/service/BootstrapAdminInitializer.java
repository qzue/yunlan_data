package com.yunlan.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yunlan.system.entity.SysRole;
import com.yunlan.system.entity.SysUser;
import com.yunlan.system.mapper.SysRoleMapper;
import com.yunlan.system.mapper.SysUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.yunlan.common.security.PasswordPolicy;

/**
 * 空生产库的首个管理员安全引导。
 * 密码只从环境变量读取，创建完成后应移除 BOOTSTRAP_ADMIN_PASSWORD 并重启服务。
 */
@Slf4j
@Component
public class BootstrapAdminInitializer implements ApplicationRunner {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;
    private final String username;
    private final String password;
    private final PasswordPolicy passwordPolicy;

    public BootstrapAdminInitializer(SysUserMapper userMapper, SysRoleMapper roleMapper,
                                     PasswordEncoder passwordEncoder, JdbcTemplate jdbcTemplate,
                                     PasswordPolicy passwordPolicy,
                                     @Value("${yunlan.bootstrap-admin.username:admin}") String username,
                                     @Value("${yunlan.bootstrap-admin.password:}") String password) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
        this.passwordPolicy = passwordPolicy;
        this.username = username;
        this.password = password;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) {
        if (userMapper.selectCount(null) > 0) {
            return;
        }
        if (!StringUtils.hasText(password)) {
            log.warn("系统尚无登录账号。请临时设置 BOOTSTRAP_ADMIN_PASSWORD（至少 12 位）后重启以创建首个管理员");
            return;
        }
        passwordPolicy.validate(password);
        if (!StringUtils.hasText(username)) {
            throw new IllegalStateException("BOOTSTRAP_ADMIN_USERNAME 不能为空");
        }
        SysRole adminRole = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, "ADMIN")
                .eq(SysRole::getStatus, 1));
        if (adminRole == null) {
            throw new IllegalStateException("缺少启用状态的 ADMIN 角色，无法创建首个管理员");
        }

        SysUser user = new SysUser();
        user.setUsername(username.trim());
        user.setPassword(passwordEncoder.encode(password));
        user.setRealName("系统管理员");
        user.setDeptId(1L);
        user.setPositionName("系统管理员");
        user.setStatus(1);
        userMapper.insert(user);
        jdbcTemplate.update("INSERT INTO sys_user_role (user_id, role_id) VALUES (?, ?)",
                user.getId(), adminRole.getId());
        log.warn("已创建首个管理员账号 {}。请立即移除 BOOTSTRAP_ADMIN_PASSWORD 并重启服务", username);
    }
}
