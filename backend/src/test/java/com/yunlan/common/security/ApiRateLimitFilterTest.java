package com.yunlan.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ApiRateLimitFilterTest {

    @Test
    void fallsBackToLocalLimitWhenRedisIsUnavailable() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        when(redis.execute(any(), any(), any())).thenThrow(new RuntimeException("redis down"));
        ApiRateLimitFilter filter = new ApiRateLimitFilter(
                redis, new ObjectMapper(), new ClientIpResolver(false), 60);

        for (int i = 0; i < 60; i++) {
            assertTrue(filter.tryAcquire("127.0.0.1"));
        }
        assertFalse(filter.tryAcquire("127.0.0.1"));
        assertTrue(filter.tryAcquire("127.0.0.2"));
    }

    @Test
    void rejectsUnsafeConfiguration() {
        assertThrows(IllegalArgumentException.class,
                () -> new ApiRateLimitFilter(mock(StringRedisTemplate.class), new ObjectMapper(),
                        new ClientIpResolver(false), 10));
    }
}
