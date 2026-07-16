package com.yunlan.common.security;

import com.yunlan.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 登录失败窗口限流：15 分钟内同一账号与来源最多 5 次失败。 */
@Slf4j
@Service
public class LoginAttemptService {

    static final int MAX_FAILURES = 5;
    static final Duration WINDOW = Duration.ofMinutes(15);
    private static final String PREFIX = "yunlan:auth:login-fail:";

    private final StringRedisTemplate redisTemplate;
    private final Map<String, LocalAttempt> localAttempts = new ConcurrentHashMap<>();

    public LoginAttemptService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void assertAllowed(String username, String clientIp) {
        String key = key(username, clientIp);
        try {
            String count = redisTemplate.opsForValue().get(PREFIX + key);
            if (count != null && Integer.parseInt(count) >= MAX_FAILURES) {
                throw blocked();
            }
            return;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.warn("登录限流读取 Redis 失败，使用本机兜底: {}", e.getMessage());
        }
        LocalAttempt attempt = localAttempts.get(key);
        if (attempt != null && attempt.expiresAt().isAfter(Instant.now())
                && attempt.failures() >= MAX_FAILURES) {
            throw blocked();
        }
    }

    public void recordFailure(String username, String clientIp) {
        String key = key(username, clientIp);
        try {
            Long count = redisTemplate.opsForValue().increment(PREFIX + key);
            if (count != null && count == 1) {
                redisTemplate.expire(PREFIX + key, WINDOW);
            }
        } catch (Exception e) {
            log.warn("登录限流写入 Redis 失败，使用本机兜底: {}", e.getMessage());
        }
        localAttempts.compute(key, (ignored, current) -> {
            Instant now = Instant.now();
            if (current == null || current.expiresAt().isBefore(now)) {
                return new LocalAttempt(1, now.plus(WINDOW));
            }
            return new LocalAttempt(current.failures() + 1, current.expiresAt());
        });
    }

    public void clear(String username, String clientIp) {
        String key = key(username, clientIp);
        localAttempts.remove(key);
        try {
            redisTemplate.delete(PREFIX + key);
        } catch (Exception e) {
            log.warn("登录限流清理 Redis 失败: {}", e.getMessage());
        }
    }

    private String key(String username, String clientIp) {
        String value = String.valueOf(username).trim().toLowerCase() + "|" + String.valueOf(clientIp);
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("无法构建登录限流键", e);
        }
    }

    private BusinessException blocked() {
        return new BusinessException("登录失败次数过多，请 15 分钟后重试");
    }

    private record LocalAttempt(int failures, Instant expiresAt) {
    }
}
