package com.yunlan.common.security;

import org.springframework.stereotype.Component;

/**
 * 权限校验，供 @PreAuthorize("@permission.hasPermission('analysis:sales:view')") 使用
 */
@Component("permission")
public class PermissionChecker {

    public boolean hasPermission(String code) {
        return SecurityUtil.getLoginUser().hasPermission(code);
    }
}
