package com.yunlan.system.service;

import com.yunlan.common.exception.BusinessException;
import com.yunlan.common.security.JwtUtil;
import com.yunlan.common.security.LoginUser;
import com.yunlan.common.security.LoginAttemptService;
import com.yunlan.common.security.TokenRevocationService;
import com.yunlan.common.security.PasswordPolicy;
import com.yunlan.system.entity.SysPermission;
import com.yunlan.system.entity.SysUser;
import com.yunlan.system.mapper.SysPermissionMapper;
import com.yunlan.system.mapper.SysUserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AuthService {

    private final SysUserMapper userMapper;
    private final SysPermissionMapper permissionMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final LoginUserService loginUserService;
    private final com.yunlan.system.mapper.SysLoginLogMapper loginLogMapper;
    private final LoginAttemptService loginAttemptService;
    private final TokenRevocationService tokenRevocationService;
    private final PasswordPolicy passwordPolicy;

    public AuthService(SysUserMapper userMapper, SysPermissionMapper permissionMapper,
                       PasswordEncoder passwordEncoder, JwtUtil jwtUtil,
                       LoginUserService loginUserService,
                       com.yunlan.system.mapper.SysLoginLogMapper loginLogMapper,
                       LoginAttemptService loginAttemptService,
                       TokenRevocationService tokenRevocationService,
                       PasswordPolicy passwordPolicy) {
        this.userMapper = userMapper;
        this.permissionMapper = permissionMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.loginUserService = loginUserService;
        this.loginLogMapper = loginLogMapper;
        this.loginAttemptService = loginAttemptService;
        this.tokenRevocationService = tokenRevocationService;
        this.passwordPolicy = passwordPolicy;
    }

    public String login(String username, String password, String clientIp) {
        loginAttemptService.assertAllowed(username, clientIp);
        SysUser user = userMapper.selectByUsername(username);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            loginAttemptService.recordFailure(username, clientIp);
            writeLoginLog(username, user, clientIp, 0, "用户名或密码错误");
            throw new BusinessException("用户名或密码错误");
        }
        loginAttemptService.clear(username, clientIp);
        if (user.getStatus() == null || user.getStatus() != 1) {
            writeLoginLog(username, user, clientIp, 0, "账号已被禁用");
            throw new BusinessException("账号已被禁用");
        }
        SysUser update = new SysUser();
        update.setId(user.getId());
        update.setLastLoginTime(LocalDateTime.now());
        update.setLastLoginIp(clientIp);
        userMapper.updateById(update);
        writeLoginLog(username, user, clientIp, 1, "登录成功");

        return jwtUtil.createToken(user.getId(), user.getUsername(),
                user.getTokenVersion() == null ? 0 : user.getTokenVersion());
    }

    public void verifyPassword(Long userId, String password, String clientIp) {
        SysUser user = userMapper.selectById(userId);
        String username = user == null ? String.valueOf(userId) : user.getUsername();
        loginAttemptService.assertAllowed(username, clientIp);
        if (user == null || user.getStatus() == null || user.getStatus() != 1
                || !passwordEncoder.matches(password, user.getPassword())) {
            loginAttemptService.recordFailure(username, clientIp);
            throw new BusinessException("密码错误");
        }
        loginAttemptService.clear(username, clientIp);
    }

    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, String currentPassword, String newPassword, String clientIp) {
        SysUser user = userMapper.selectById(userId);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("账号不可用");
        }
        loginAttemptService.assertAllowed(user.getUsername(), clientIp);
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            loginAttemptService.recordFailure(user.getUsername(), clientIp);
            throw new BusinessException("当前密码错误");
        }
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new BusinessException("新密码不能与当前密码相同");
        }
        passwordPolicy.validate(newPassword);
        loginAttemptService.clear(user.getUsername(), clientIp);
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordUpdatedTime(LocalDateTime.now());
        user.setTokenVersion((user.getTokenVersion() == null ? 0 : user.getTokenVersion()) + 1);
        userMapper.updateById(user);
    }

    public void logout(String rawToken) {
        tokenRevocationService.revoke(jwtUtil.parseToken(rawToken));
    }

    private void writeLoginLog(String username, SysUser user, String clientIp, int status, String message) {
        try {
            com.yunlan.system.entity.SysLoginLog log = new com.yunlan.system.entity.SysLoginLog();
            log.setUsername(username);
            log.setUserId(user == null ? null : user.getId());
            log.setLoginIp(clientIp);
            log.setLoginType(1);
            log.setStatus(status);
            log.setMessage(message);
            log.setLoginTime(LocalDateTime.now());
            loginLogMapper.insert(log);
        } catch (Exception ignored) {
            // 日志写入失败不影响登录
        }
    }

    /** 当前用户信息 + 权限码 + 菜单树（前端动态路由数据源） */
    public Map<String, Object> userinfo(LoginUser loginUser) {
        SysUser user = userMapper.selectById(loginUser.getUserId());
        Map<String, Object> result = new HashMap<>();
        result.put("userId", loginUser.getUserId());
        result.put("username", loginUser.getUsername());
        result.put("realName", user == null ? loginUser.getRealName() : user.getRealName());
        result.put("phone", user == null ? "" : valueOrEmpty(user.getPhone()));
        result.put("email", user == null ? "" : valueOrEmpty(user.getEmail()));
        result.put("avatar", user == null ? "" : valueOrEmpty(user.getAvatar()));
        result.put("positionName", user == null ? "" : valueOrEmpty(user.getPositionName()));
        result.put("deptId", loginUser.getDeptId());
        result.put("roles", loginUser.getRoles());
        result.put("permissions", loginUser.getPermissions());
        result.put("dataScope", loginUser.getDataScope());
        result.put("menus", menus(loginUser));
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(Long userId, String realName, String phone, String email,
                              String positionName) {
        SysUser current = userMapper.selectById(userId);
        if (current == null || current.getStatus() == null || current.getStatus() != 1) {
            throw new BusinessException("账号不可用");
        }
        String normalizedName = trimToEmpty(realName);
        String normalizedPhone = trimToEmpty(phone);
        String normalizedEmail = trimToEmpty(email);
        String normalizedPosition = trimToEmpty(positionName);
        if (normalizedName.isEmpty() || normalizedName.length() > 50) {
            throw new BusinessException("姓名不能为空且不能超过 50 个字符");
        }
        if (!normalizedPhone.isEmpty() && !normalizedPhone.matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException("手机号格式不正确");
        }
        if (!normalizedEmail.isEmpty()
                && !normalizedEmail.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new BusinessException("邮箱格式不正确");
        }
        if (normalizedPosition.length() > 100) {
            throw new BusinessException("职位不能超过 100 个字符");
        }
        SysUser update = new SysUser();
        update.setId(userId);
        update.setRealName(normalizedName);
        update.setPhone(normalizedPhone);
        update.setEmail(normalizedEmail);
        update.setPositionName(normalizedPosition);
        userMapper.updateById(update);
    }

    private static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private static String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    public List<Map<String, Object>> menus(LoginUser loginUser) {
        return buildMenuTree(permissionMapper.selectMenusByUserId(loginUser.getUserId()));
    }

    private List<Map<String, Object>> buildMenuTree(List<SysPermission> menus) {
        Map<Long, Map<String, Object>> nodeMap = new LinkedHashMap<>();
        for (SysPermission menu : menus) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", menu.getId());
            node.put("parentId", menu.getParentId());
            node.put("name", menu.getPermissionName());
            node.put("code", menu.getPermissionCode());
            node.put("type", menu.getPermissionType());
            node.put("path", menu.getPath());
            node.put("component", menu.getComponent());
            node.put("icon", menu.getIcon());
            node.put("children", new ArrayList<Map<String, Object>>());
            nodeMap.put(menu.getId(), node);
        }
        List<Map<String, Object>> roots = new ArrayList<>();
        for (Map<String, Object> node : nodeMap.values()) {
            Long parentId = (Long) node.get("parentId");
            Map<String, Object> parent = nodeMap.get(parentId);
            if (parent != null) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> children = (List<Map<String, Object>>) parent.get("children");
                children.add(node);
            } else {
                roots.add(node);
            }
        }
        return roots;
    }
}
