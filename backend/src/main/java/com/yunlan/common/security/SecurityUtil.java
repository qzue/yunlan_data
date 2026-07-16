package com.yunlan.common.security;

import com.yunlan.common.exception.BusinessException;
import com.yunlan.common.result.Result;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtil {

    private SecurityUtil() {
    }

    public static LoginUser getLoginUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof LoginUser user) {
            return user;
        }
        throw new BusinessException(Result.UNAUTHORIZED, "未登录或登录已过期");
    }
}
