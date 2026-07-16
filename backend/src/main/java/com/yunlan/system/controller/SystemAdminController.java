package com.yunlan.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunlan.common.exception.BusinessException;
import com.yunlan.common.log.OperationLog;
import com.yunlan.common.result.PageResult;
import com.yunlan.common.result.Result;
import com.yunlan.common.security.SecurityUtil;
import com.yunlan.common.security.PasswordPolicy;
import com.yunlan.common.util.MaskUtil;
import com.yunlan.system.entity.SysDept;
import com.yunlan.system.entity.SysLoginLog;
import com.yunlan.system.entity.SysOperationLog;
import com.yunlan.system.entity.SysPermission;
import com.yunlan.system.entity.SysRole;
import com.yunlan.system.entity.SysUser;
import com.yunlan.system.mapper.SysDeptMapper;
import com.yunlan.system.mapper.SysLoginLogMapper;
import com.yunlan.system.mapper.SysOperationLogMapper;
import com.yunlan.system.mapper.SysPermissionMapper;
import com.yunlan.system.mapper.SysRoleMapper;
import com.yunlan.system.mapper.SysUserMapper;
import lombok.Data;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 系统管理：用户 / 角色（权限授权）/ 部门 / 菜单 / 日志
 */
@RestController
@RequestMapping("/api/system")
public class SystemAdminController {

    private static final String SENSITIVE_DATA_PERMISSION = "data:sensitive:phone:view";
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9._-]{3,64}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysDeptMapper deptMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysOperationLogMapper operationLogMapper;
    private final SysLoginLogMapper loginLogMapper;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;
    private final PasswordPolicy passwordPolicy;

    public SystemAdminController(SysUserMapper userMapper, SysRoleMapper roleMapper,
                                 SysDeptMapper deptMapper, SysPermissionMapper permissionMapper,
                                 SysOperationLogMapper operationLogMapper,
                                 SysLoginLogMapper loginLogMapper,
                                 PasswordEncoder passwordEncoder, JdbcTemplate jdbcTemplate,
                                 PasswordPolicy passwordPolicy) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.deptMapper = deptMapper;
        this.permissionMapper = permissionMapper;
        this.operationLogMapper = operationLogMapper;
        this.loginLogMapper = loginLogMapper;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
        this.passwordPolicy = passwordPolicy;
    }

    // ===== 用户管理 =====

    @PreAuthorize("@permission.hasPermission('system:user:view')")
    @GetMapping("/users")
    public Result<PageResult<SysUser>> users(@RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "20") int pageSize,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) Long deptId,
                                             @RequestParam(required = false) Integer status) {
        IPage<SysUser> page = userMapper.selectPage(new Page<>(pageNum, Math.min(pageSize, 100)),
                new LambdaQueryWrapper<SysUser>()
                        .and(keyword != null && !keyword.isEmpty(), w -> w
                                .like(SysUser::getUsername, keyword)
                                .or().like(SysUser::getRealName, keyword)
                                .or().like(SysUser::getPhone, keyword)
                                .or().like(SysUser::getEmail, keyword))
                        .eq(deptId != null, SysUser::getDeptId, deptId)
                        .eq(status != null, SysUser::getStatus, status)
                        .orderByAsc(SysUser::getId));
        boolean showSensitive = SecurityUtil.getLoginUser().hasPermission(SENSITIVE_DATA_PERMISSION);
        maskUserSensitiveFields(page.getRecords(), showSensitive);
        return Result.ok(new PageResult<>(page.getTotal(), page.getRecords()));
    }

    static void maskUserSensitiveFields(List<SysUser> users, boolean showSensitive) {
        users.forEach(user -> {
            user.setPassword(null);
            if (!showSensitive) {
                user.setPhone(MaskUtil.maskPhone(user.getPhone()));
                user.setEmail(MaskUtil.maskEmail(user.getEmail()));
            }
        });
    }

    @PreAuthorize("@permission.hasPermission('system:user:view')")
    @GetMapping("/users/{id}/roles")
    public Result<List<Long>> userRoles(@PathVariable Long id) {
        return Result.ok(jdbcTemplate.queryForList(
                "SELECT role_id FROM sys_user_role WHERE user_id = ?", Long.class, id));
    }

    @Data
    public static class UserRequest {
        private String username;
        private String realName;
        private String phone;
        private String email;
        private Long deptId;
        private String positionName;
        private Integer status;
        private String password;
        private List<Long> roleIds;
    }

    @PreAuthorize("@permission.hasPermission('system:user:edit')")
    @OperationLog(module = "系统管理", type = "CREATE", name = "新增用户")
    @PostMapping("/users")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> createUser(@RequestBody UserRequest request) {
        if (isBlank(request.getUsername()) || isBlank(request.getPassword())) {
            throw new BusinessException("用户名和初始密码不能为空");
        }
        validateUserProfile(request);
        if (!USERNAME_PATTERN.matcher(request.getUsername().trim()).matches()) {
            throw new BusinessException("用户名必须为 3-64 位字母、数字、点、下划线或短横线");
        }
        validatePassword(request.getPassword());
        validateUserStatus(request.getStatus());
        if (userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.getUsername().trim())) > 0) {
            throw new BusinessException("登录账号已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(request.getUsername().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName().trim());
        user.setPhone(trimToEmpty(request.getPhone()));
        user.setEmail(trimToEmpty(request.getEmail()));
        user.setDeptId(request.getDeptId());
        user.setPositionName(trimToEmpty(request.getPositionName()));
        user.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        userMapper.insert(user);
        saveUserRoles(user.getId(), request.getRoleIds());
        return Result.ok();
    }

    @PreAuthorize("@permission.hasPermission('system:user:edit')")
    @OperationLog(module = "系统管理", type = "UPDATE", name = "修改用户")
    @PutMapping("/users/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody UserRequest request) {
        if (userMapper.selectById(id) == null) {
            throw new BusinessException("用户不存在");
        }
        validateUserProfile(request);
        ensureLastAdminRemains(id, request.getStatus(), request.getRoleIds(), false);
        SysUser user = new SysUser();
        validateUserStatus(request.getStatus());
        user.setId(id);
        user.setRealName(request.getRealName().trim());
        user.setPhone(trimToEmpty(request.getPhone()));
        user.setEmail(trimToEmpty(request.getEmail()));
        user.setDeptId(request.getDeptId());
        user.setPositionName(trimToEmpty(request.getPositionName()));
        user.setStatus(request.getStatus());
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            validatePassword(request.getPassword());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        userMapper.updateById(user);
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            jdbcTemplate.update("UPDATE sys_user SET token_version = token_version + 1, "
                    + "password_updated_time = NOW() WHERE id = ?", id);
        }
        if (Integer.valueOf(0).equals(request.getStatus())) {
            jdbcTemplate.update("UPDATE sys_user SET token_version = token_version + 1 WHERE id = ?", id);
        }
        if (request.getRoleIds() != null) {
            saveUserRoles(id, request.getRoleIds());
        }
        return Result.ok();
    }

    @PreAuthorize("@permission.hasPermission('system:user:edit')")
    @OperationLog(module = "系统管理", type = "DELETE", name = "删除用户")
    @DeleteMapping("/users/{id}")
    @Transactional
    public Result<Void> deleteUser(@PathVariable Long id) {
        if (SecurityUtil.getLoginUser().getUserId().equals(id)) {
            throw new BusinessException("不能删除当前登录用户");
        }
        if (userMapper.selectById(id) == null) {
            throw new BusinessException("用户不存在");
        }
        ensureLastAdminRemains(id, null, null, true);
        jdbcTemplate.update("DELETE FROM sys_user_role WHERE user_id = ?", id);
        userMapper.deleteById(id);
        return Result.ok();
    }

    private void saveUserRoles(Long userId, List<Long> roleIds) {
        if (roleIds == null) {
            return;
        }
        Set<Long> uniqueRoleIds = roleIds.stream()
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet());
        if (!uniqueRoleIds.isEmpty() && roleMapper.selectBatchIds(uniqueRoleIds).size() != uniqueRoleIds.size()) {
            throw new BusinessException("包含不存在的角色");
        }
        Long adminRoleId = jdbcTemplate.queryForObject(
                "SELECT id FROM sys_role WHERE role_code = 'ADMIN' AND deleted = 0 LIMIT 1", Long.class);
        if (adminRoleId != null && uniqueRoleIds.contains(adminRoleId)
                && !SecurityUtil.getLoginUser().getRoles().contains("ADMIN")) {
            throw new org.springframework.security.access.AccessDeniedException("只有系统管理员可以授予 ADMIN 角色");
        }
        jdbcTemplate.update("DELETE FROM sys_user_role WHERE user_id = ?", userId);
        for (Long roleId : uniqueRoleIds) {
            jdbcTemplate.update("INSERT INTO sys_user_role (user_id, role_id) VALUES (?, ?)",
                    userId, roleId);
        }
    }

    private void ensureLastAdminRemains(Long userId, Integer requestedStatus,
                                        List<Long> requestedRoleIds, boolean deleting) {
        Long isAdmin = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_user_role ur JOIN sys_role r ON ur.role_id = r.id "
                        + "WHERE ur.user_id = ? AND r.role_code = 'ADMIN' AND r.deleted = 0",
                Long.class, userId);
        if (isAdmin == null || isAdmin == 0) {
            return;
        }
        boolean removesAdminRole = false;
        if (requestedRoleIds != null) {
            Long adminRoleId = jdbcTemplate.queryForObject(
                    "SELECT id FROM sys_role WHERE role_code = 'ADMIN' AND deleted = 0 LIMIT 1", Long.class);
            removesAdminRole = adminRoleId != null && !requestedRoleIds.contains(adminRoleId);
        }
        if (!deleting && !Integer.valueOf(0).equals(requestedStatus) && !removesAdminRole) {
            return;
        }
        // 锁定同一 ADMIN 角色行，使并发禁用、删用户或移除角色串行执行。
        // 后续计数和实际修改位于同一事务，第二个请求会在获得锁后看到最新结果。
        jdbcTemplate.queryForObject(
                "SELECT id FROM sys_role WHERE role_code = 'ADMIN' AND deleted = 0 FOR UPDATE",
                Long.class);
        Long enabledAdmins = jdbcTemplate.queryForObject(
                "SELECT COUNT(DISTINCT u.id) FROM sys_user u "
                        + "JOIN sys_user_role ur ON u.id = ur.user_id "
                        + "JOIN sys_role r ON ur.role_id = r.id "
                        + "WHERE u.status = 1 AND u.deleted = 0 AND r.status = 1 AND r.deleted = 0 "
                        + "AND r.role_code = 'ADMIN'", Long.class);
        if (enabledAdmins == null || enabledAdmins <= 1) {
            throw new BusinessException("必须至少保留一个启用状态的系统管理员");
        }
    }

    private void validatePassword(String password) {
        passwordPolicy.validate(password);
    }

    private void validateUserStatus(Integer status) {
        if (status != null && status != 0 && status != 1) {
            throw new BusinessException("用户状态不合法");
        }
    }

    private void validateUserProfile(UserRequest request) {
        String realName = request.getRealName() == null ? "" : request.getRealName().trim();
        String phone = trimToEmpty(request.getPhone());
        String email = trimToEmpty(request.getEmail());
        String position = trimToEmpty(request.getPositionName());
        if (realName.isEmpty() || realName.length() > 64) {
            throw new BusinessException("姓名不能为空且不能超过 64 个字符");
        }
        if (!phone.isEmpty() && !PHONE_PATTERN.matcher(phone).matches()) {
            throw new BusinessException("手机号格式不正确");
        }
        if (!email.isEmpty() && (email.length() > 128 || !EMAIL_PATTERN.matcher(email).matches())) {
            throw new BusinessException("邮箱格式不正确且不能超过 128 个字符");
        }
        if (position.length() > 64) {
            throw new BusinessException("岗位名称不能超过 64 个字符");
        }
    }

    private static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    // ===== 角色管理 =====

    @PreAuthorize("@permission.hasPermission('system:role:view')")
    @GetMapping("/roles")
    public Result<List<SysRole>> roles(@RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) Integer dataScope,
                                       @RequestParam(required = false) Integer status) {
        return Result.ok(roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .and(keyword != null && !keyword.isEmpty(), w -> w
                        .like(SysRole::getRoleCode, keyword)
                        .or().like(SysRole::getRoleName, keyword)
                        .or().like(SysRole::getRemark, keyword))
                .eq(dataScope != null, SysRole::getDataScope, dataScope)
                .eq(status != null, SysRole::getStatus, status)
                .orderByAsc(SysRole::getSortOrder)));
    }

    @PreAuthorize("@permission.hasPermission('system:role:view')")
    @GetMapping("/roles/{id}/permissions")
    public Result<List<Long>> rolePermissions(@PathVariable Long id) {
        return Result.ok(jdbcTemplate.queryForList(
                "SELECT permission_id FROM sys_role_permission WHERE role_id = ?", Long.class, id));
    }

    @PreAuthorize("hasRole('ADMIN') and @permission.hasPermission('system:role:edit')")
    @OperationLog(module = "系统管理", type = "CREATE", name = "新增角色")
    @PostMapping("/roles")
    public Result<Void> createRole(@RequestBody SysRole request) {
        validateRole(request, null);
        request.setId(null);
        request.setRoleCode(request.getRoleCode().trim());
        request.setRoleName(request.getRoleName().trim());
        request.setRoleType(2);
        request.setDataScope(request.getDataScope() == null ? 4 : request.getDataScope());
        request.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        request.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        roleMapper.insert(request);
        return Result.ok();
    }

    @PreAuthorize("hasRole('ADMIN') and @permission.hasPermission('system:role:edit')")
    @OperationLog(module = "系统管理", type = "UPDATE", name = "修改角色")
    @PutMapping("/roles/{id}")
    public Result<Void> updateRole(@PathVariable Long id, @RequestBody SysRole request) {
        SysRole existing = roleMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("角色不存在");
        }
        rejectBuiltInRoleMutation(existing);
        validateRole(request, id);
        SysRole update = new SysRole();
        update.setId(id);
        update.setRoleCode(request.getRoleCode().trim());
        update.setRoleName(request.getRoleName().trim());
        update.setDataScope(request.getDataScope());
        update.setSortOrder(request.getSortOrder());
        update.setStatus(request.getStatus());
        update.setRemark(request.getRemark());
        roleMapper.updateById(update);
        return Result.ok();
    }

    @PreAuthorize("hasRole('ADMIN') and @permission.hasPermission('system:role:edit')")
    @OperationLog(module = "系统管理", type = "DELETE", name = "删除角色")
    @DeleteMapping("/roles/{id}")
    @Transactional
    public Result<Void> deleteRole(@PathVariable Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        if (role.getRoleType() != null && role.getRoleType() == 1) {
            throw new BusinessException("内置角色不能删除");
        }
        Long userCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_user_role WHERE role_id = ?", Long.class, id);
        if (userCount != null && userCount > 0) {
            throw new BusinessException("该角色仍关联用户，不能删除");
        }
        jdbcTemplate.update("DELETE FROM sys_role_permission WHERE role_id = ?", id);
        jdbcTemplate.update("DELETE FROM sys_role_dept WHERE role_id = ?", id);
        roleMapper.deleteById(id);
        return Result.ok();
    }

    private void validateRole(SysRole request, Long excludeId) {
        if (isBlank(request.getRoleCode()) || isBlank(request.getRoleName())) {
            throw new BusinessException("角色编码和角色名称不能为空");
        }
        if (request.getDataScope() != null && (request.getDataScope() < 1 || request.getDataScope() > 5)) {
            throw new BusinessException("数据权限范围不合法");
        }
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, request.getRoleCode().trim())
                .ne(excludeId != null, SysRole::getId, excludeId);
        if (roleMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("角色编码已存在");
        }
    }

    @Data
    public static class RolePermissionRequest {
        private List<Long> permissionIds;
        private Integer dataScope;
    }

    @PreAuthorize("hasRole('ADMIN') and @permission.hasPermission('system:role:edit')")
    @OperationLog(module = "系统管理", type = "UPDATE", name = "修改角色权限")
    @PutMapping("/roles/{id}/permissions")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> saveRolePermissions(@PathVariable Long id,
                                            @RequestBody RolePermissionRequest request) {
        SysRole existing = roleMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("角色不存在");
        }
        rejectBuiltInRoleMutation(existing);
        if (request.getDataScope() != null
                && (request.getDataScope() < 1 || request.getDataScope() > 5)) {
            throw new BusinessException("数据权限范围不合法");
        }
        if (request.getPermissionIds() != null) {
            Set<Long> permissionIds = request.getPermissionIds().stream()
                    .filter(Objects::nonNull)
                    .collect(java.util.stream.Collectors.toSet());
            if (!permissionIds.isEmpty()
                    && permissionMapper.selectBatchIds(permissionIds).size() != permissionIds.size()) {
                throw new BusinessException("包含不存在的权限");
            }
            jdbcTemplate.update("DELETE FROM sys_role_permission WHERE role_id = ?", id);
            for (Long permissionId : permissionIds) {
                jdbcTemplate.update(
                        "INSERT INTO sys_role_permission (role_id, permission_id) VALUES (?, ?)",
                        id, permissionId);
            }
        }
        if (request.getDataScope() != null) {
            SysRole role = new SysRole();
            role.setId(id);
            role.setDataScope(request.getDataScope());
            roleMapper.updateById(role);
        }
        return Result.ok();
    }

    /**
     * 内置角色是系统的权限基线，尤其 ADMIN 必须始终保有完整管理能力。
     * 如需调整权限，应新建自定义角色，避免误操作或委派管理员造成系统锁死。
     */
    private void rejectBuiltInRoleMutation(SysRole role) {
        if (Integer.valueOf(1).equals(role.getRoleType())) {
            throw new BusinessException("内置角色不可修改，请新建自定义角色");
        }
    }

    // ===== 部门管理 =====

    @PreAuthorize("@permission.hasPermission('system:dept:view')")
    @GetMapping("/depts")
    public Result<List<SysDept>> depts(@RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) Integer status) {
        return Result.ok(deptMapper.selectList(new LambdaQueryWrapper<SysDept>()
                .and(keyword != null && !keyword.isEmpty(), w -> w
                        .like(SysDept::getDeptCode, keyword)
                        .or().like(SysDept::getDeptName, keyword)
                        .or().like(SysDept::getRemark, keyword))
                .eq(status != null, SysDept::getStatus, status)
                .orderByAsc(SysDept::getSortOrder)));
    }

    @PreAuthorize("@permission.hasPermission('system:dept:edit')")
    @OperationLog(module = "系统管理", type = "CREATE", name = "新增部门")
    @PostMapping("/depts")
    public Result<Void> createDept(@RequestBody SysDept dept) {
        if (dept.getParentId() != null && dept.getParentId() > 0) {
            SysDept parent = deptMapper.selectById(dept.getParentId());
            if (parent == null) {
                throw new BusinessException("父部门不存在");
            }
            dept.setAncestors(parent.getAncestors() + "," + parent.getId());
        } else {
            dept.setParentId(0L);
            dept.setAncestors("0");
        }
        deptMapper.insert(dept);
        return Result.ok();
    }

    @PreAuthorize("@permission.hasPermission('system:dept:edit')")
    @OperationLog(module = "系统管理", type = "UPDATE", name = "修改部门")
    @PutMapping("/depts/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> updateDept(@PathVariable Long id, @RequestBody SysDept dept) {
        SysDept existing = deptMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("部门不存在");
        }
        Long parentId = dept.getParentId() == null ? 0L : dept.getParentId();
        String newAncestors = "0";
        if (parentId > 0) {
            if (createsDeptCycle(id, parentId)) {
                throw new BusinessException("不能将部门移动到自身或自己的下级部门");
            }
            SysDept parent = deptMapper.selectById(parentId);
            if (parent == null) {
                throw new BusinessException("父部门不存在");
            }
            newAncestors = parent.getAncestors() + "," + parent.getId();
        }
        String oldPath = existing.getAncestors() + "," + id;
        String newPath = newAncestors + "," + id;
        dept.setId(id);
        dept.setParentId(parentId);
        dept.setAncestors(newAncestors);
        deptMapper.updateById(dept);
        if (!oldPath.equals(newPath)) {
            List<SysDept> descendants = deptMapper.selectList(new LambdaQueryWrapper<SysDept>()
                    .likeRight(SysDept::getAncestors, oldPath));
            for (SysDept descendant : descendants) {
                SysDept update = new SysDept();
                update.setId(descendant.getId());
                update.setAncestors(newPath + descendant.getAncestors().substring(oldPath.length()));
                deptMapper.updateById(update);
            }
        }
        return Result.ok();
    }

    private boolean createsDeptCycle(Long id, Long parentId) {
        Long cursor = parentId;
        Set<Long> visited = new java.util.HashSet<>();
        while (cursor != null && cursor > 0 && visited.add(cursor)) {
            if (id.equals(cursor)) {
                return true;
            }
            SysDept parent = deptMapper.selectById(cursor);
            cursor = parent == null ? 0L : parent.getParentId();
        }
        return cursor != null && cursor > 0;
    }

    @PreAuthorize("@permission.hasPermission('system:dept:edit')")
    @OperationLog(module = "系统管理", type = "DELETE", name = "删除部门")
    @DeleteMapping("/depts/{id}")
    public Result<Void> deleteDept(@PathVariable Long id) {
        Long children = deptMapper.selectCount(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getParentId, id));
        if (children > 0) {
            throw new BusinessException("存在下级部门，不能删除");
        }
        Long users = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getDeptId, id));
        if (users > 0) {
            throw new BusinessException("部门下存在用户，不能删除");
        }
        deptMapper.deleteById(id);
        return Result.ok();
    }

    // ===== 菜单权限 =====

    @PreAuthorize("@permission.hasPermission('system:menu:view')")
    @GetMapping("/permissions")
    public Result<List<SysPermission>> permissions(@RequestParam(required = false) String keyword,
                                                   @RequestParam(required = false) String permissionType,
                                                   @RequestParam(required = false) Integer status) {
        return Result.ok(permissionMapper.selectList(new LambdaQueryWrapper<SysPermission>()
                .and(keyword != null && !keyword.isEmpty(), w -> w
                        .like(SysPermission::getPermissionName, keyword)
                        .or().like(SysPermission::getPermissionCode, keyword)
                        .or().like(SysPermission::getPath, keyword))
                .eq(permissionType != null && !permissionType.isEmpty(),
                        SysPermission::getPermissionType, permissionType)
                .eq(status != null, SysPermission::getStatus, status)
                .orderByAsc(SysPermission::getParentId)
                .orderByAsc(SysPermission::getSortOrder)));
    }

    @PreAuthorize("@permission.hasPermission('system:menu:edit')")
    @OperationLog(module = "系统管理", type = "CREATE", name = "新增权限")
    @PostMapping("/permissions")
    public Result<Void> createPermission(@RequestBody SysPermission request) {
        validatePermission(request, null);
        request.setId(null);
        request.setPermissionCode(request.getPermissionCode().trim());
        request.setPermissionName(request.getPermissionName().trim());
        request.setParentId(request.getParentId() == null ? 0L : request.getParentId());
        request.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        request.setVisible(request.getVisible() == null ? 1 : request.getVisible());
        request.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        permissionMapper.insert(request);
        return Result.ok();
    }

    @PreAuthorize("@permission.hasPermission('system:menu:edit')")
    @OperationLog(module = "系统管理", type = "UPDATE", name = "修改权限")
    @PutMapping("/permissions/{id}")
    public Result<Void> updatePermission(@PathVariable Long id, @RequestBody SysPermission request) {
        if (permissionMapper.selectById(id) == null) {
            throw new BusinessException("权限不存在");
        }
        validatePermission(request, id);
        request.setId(id);
        request.setPermissionCode(request.getPermissionCode().trim());
        request.setPermissionName(request.getPermissionName().trim());
        request.setParentId(request.getParentId() == null ? 0L : request.getParentId());
        permissionMapper.updateById(request);
        return Result.ok();
    }

    @PreAuthorize("@permission.hasPermission('system:menu:edit')")
    @OperationLog(module = "系统管理", type = "DELETE", name = "删除权限")
    @DeleteMapping("/permissions/{id}")
    public Result<Void> deletePermission(@PathVariable Long id) {
        if (permissionMapper.selectById(id) == null) {
            throw new BusinessException("权限不存在");
        }
        if (permissionMapper.selectCount(new LambdaQueryWrapper<SysPermission>()
                .eq(SysPermission::getParentId, id)) > 0) {
            throw new BusinessException("存在下级权限，请先处理下级节点");
        }
        Long roleCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_role_permission WHERE permission_id = ?", Long.class, id);
        if (roleCount != null && roleCount > 0) {
            throw new BusinessException("该权限仍被角色使用，请先取消角色授权");
        }
        permissionMapper.deleteById(id);
        return Result.ok();
    }

    private void validatePermission(SysPermission request, Long excludeId) {
        if (isBlank(request.getPermissionCode()) || isBlank(request.getPermissionName())) {
            throw new BusinessException("权限编码和权限名称不能为空");
        }
        if (!Set.of("DIR", "MENU", "BUTTON", "API").contains(request.getPermissionType())) {
            throw new BusinessException("权限类型不合法");
        }
        Long parentId = request.getParentId() == null ? 0L : request.getParentId();
        if (excludeId != null && excludeId.equals(parentId)) {
            throw new BusinessException("上级权限不能选择自身");
        }
        if (parentId > 0 && permissionMapper.selectById(parentId) == null) {
            throw new BusinessException("上级权限不存在");
        }
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<SysPermission>()
                .eq(SysPermission::getPermissionCode, request.getPermissionCode().trim())
                .ne(excludeId != null, SysPermission::getId, excludeId);
        if (permissionMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("权限编码已存在");
        }
        if (excludeId != null && createsPermissionCycle(excludeId, parentId)) {
            throw new BusinessException("不能将权限移动到自己的下级节点");
        }
    }

    private boolean createsPermissionCycle(Long id, Long parentId) {
        Long cursor = parentId;
        int guard = 0;
        while (cursor != null && cursor > 0 && guard++ < 100) {
            if (id.equals(cursor)) {
                return true;
            }
            SysPermission parent = permissionMapper.selectById(cursor);
            cursor = parent == null ? 0L : parent.getParentId();
        }
        return false;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    // ===== 日志 =====

    @PreAuthorize("@permission.hasPermission('system:oplog:view')")
    @GetMapping("/operation-logs")
    public Result<PageResult<SysOperationLog>> operationLogs(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String moduleName,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) Integer status) {
        IPage<SysOperationLog> page = operationLogMapper.selectPage(
                new Page<>(pageNum, Math.min(pageSize, 100)),
                new LambdaQueryWrapper<SysOperationLog>()
                        .eq(moduleName != null && !moduleName.isEmpty(),
                                SysOperationLog::getModuleName, moduleName)
                        .and(keyword != null && !keyword.isEmpty(), w -> w
                                .like(SysOperationLog::getOperationName, keyword)
                                .or().like(SysOperationLog::getOperatorName, keyword)
                                .or().like(SysOperationLog::getRequestUri, keyword)
                                .or().like(SysOperationLog::getOperatorIp, keyword))
                        .eq(operationType != null && !operationType.isEmpty(),
                                SysOperationLog::getOperationType, operationType)
                        .eq(status != null, SysOperationLog::getStatus, status)
                        .orderByDesc(SysOperationLog::getId));
        page.getRecords().forEach(log -> {
            log.setRequestParams(MaskUtil.maskSensitive(log.getRequestParams()));
            log.setErrorMessage(MaskUtil.maskSensitive(log.getErrorMessage()));
        });
        return Result.ok(new PageResult<>(page.getTotal(), page.getRecords()));
    }

    @PreAuthorize("@permission.hasPermission('system:loginlog:view')")
    @GetMapping("/login-logs")
    public Result<PageResult<SysLoginLog>> loginLogs(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer loginType,
            @RequestParam(required = false) Integer status) {
        IPage<SysLoginLog> page = loginLogMapper.selectPage(
                new Page<>(pageNum, Math.min(pageSize, 100)),
                new LambdaQueryWrapper<SysLoginLog>()
                        .and(keyword != null && !keyword.isEmpty(), w -> w
                                .like(SysLoginLog::getUsername, keyword)
                                .or().like(SysLoginLog::getLoginIp, keyword)
                                .or().like(SysLoginLog::getMessage, keyword))
                        .eq(loginType != null, SysLoginLog::getLoginType, loginType)
                        .eq(status != null, SysLoginLog::getStatus, status)
                        .orderByDesc(SysLoginLog::getId));
        boolean showSensitive = SecurityUtil.getLoginUser().hasPermission(SENSITIVE_DATA_PERMISSION);
        if (!showSensitive) {
            page.getRecords().forEach(log ->
                    log.setUsername(MaskUtil.maskSensitive(log.getUsername())));
        }
        return Result.ok(new PageResult<>(page.getTotal(), page.getRecords()));
    }
}
