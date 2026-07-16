package com.yunlan.common.security;

import com.yunlan.common.exception.BusinessException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PasswordPolicyTest {

    private final PasswordPolicy policy = new PasswordPolicy();

    @Test
    void acceptsStrongPassword() {
        assertDoesNotThrow(() -> policy.validate("StrongPassword!2026"));
    }

    @Test
    void rejectsShortOrSingleCategoryPassword() {
        assertThrows(BusinessException.class, () -> policy.validate("123456"));
        assertThrows(BusinessException.class, () -> policy.validate("abcdefghijklmnop"));
    }
}
