package com.yunlan.common.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtUtilTest {

    @Test
    void createsTokenWithRevocableId() {
        JwtUtil jwtUtil = new JwtUtil("0123456789abcdef0123456789abcdef", 12);
        String raw = jwtUtil.createToken(42L, "admin", 7);

        JwtUtil.ParsedToken token = jwtUtil.parseToken(raw);
        assertNotNull(token);
        assertEquals(42L, token.userId());
        assertNotNull(token.tokenId());
        assertNotNull(token.expiresAt());
        assertEquals(7, token.tokenVersion());
    }

    @Test
    void rejectsWeakSecret() {
        assertThrows(IllegalArgumentException.class, () -> new JwtUtil("too-short", 12));
    }
}
