package com.yunlan.common.security;

import com.yunlan.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LoginAttemptServiceTest {

    @Test
    void blocksAfterConfiguredFailureLimit() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked")
        ValueOperations<String, String> values = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(values);
        when(values.get(anyString())).thenReturn(String.valueOf(LoginAttemptService.MAX_FAILURES));

        LoginAttemptService service = new LoginAttemptService(redis);
        assertThrows(BusinessException.class, () -> service.assertAllowed("admin", "127.0.0.1"));
    }
}
