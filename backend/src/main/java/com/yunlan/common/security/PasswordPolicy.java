package com.yunlan.common.security;

import com.yunlan.common.exception.BusinessException;
import org.springframework.stereotype.Component;

/** 企业账号统一密码复杂度策略。 */
@Component
public class PasswordPolicy {

    public void validate(String password) {
        if (password == null || password.length() < 12 || password.length() > 128) {
            throw new BusinessException("密码长度必须在 12 到 128 个字符之间");
        }
        int categories = 0;
        if (password.chars().anyMatch(Character::isUpperCase)) categories++;
        if (password.chars().anyMatch(Character::isLowerCase)) categories++;
        if (password.chars().anyMatch(Character::isDigit)) categories++;
        if (password.chars().anyMatch(ch -> !Character.isLetterOrDigit(ch))) categories++;
        if (categories < 3) {
            throw new BusinessException("密码必须包含大写字母、小写字母、数字、特殊字符中的至少三类");
        }
    }
}
