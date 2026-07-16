package com.yunlan.common.security;

import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * 登录用户上下文（认证通过后放入 SecurityContext）
 */
@Data
public class LoginUser {

    private Long userId;
    private String username;
    private String realName;
    private Long deptId;
    /** 角色编码集合 */
    private Set<String> roles;
    /** 权限编码集合 */
    private Set<String> permissions;
    /** 最宽数据权限：1全部，2本部门及下级，3本部门，4仅本人，5自定义 */
    private Integer dataScope;
    /** data_scope=5 时的自定义部门集合 */
    private List<Long> customDeptIds;
    /** 密码重置、禁用或强制退出后递增，使旧 JWT 立即失效。 */
    private Integer tokenVersion;

    public boolean hasPermission(String code) {
        return permissions != null && permissions.contains(code);
    }
}
