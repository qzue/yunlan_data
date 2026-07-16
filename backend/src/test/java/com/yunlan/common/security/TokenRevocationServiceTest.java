package com.yunlan.common.security;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class TokenRevocationServiceTest {

    @Test
    void revokedTokenIsImmediatelyRejectedLocally() {
        TokenRevocationService service = new TokenRevocationService(mock(StringRedisTemplate.class));
        JwtUtil.ParsedToken token = new JwtUtil.ParsedToken(
                1L, "token-id", new Date(System.currentTimeMillis() + 60_000), 0);

        service.revoke(token);

        assertTrue(service.isRevoked("token-id"));
    }
}
