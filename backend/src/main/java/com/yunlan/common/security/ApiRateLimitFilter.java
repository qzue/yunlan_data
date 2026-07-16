package com.yunlan.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yunlan.common.result.Result;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** 对所有业务 API 实施按客户端计数的固定窗口限流，Redis 故障时退化为单机保护。 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class ApiRateLimitFilter extends OncePerRequestFilter {

    private static final int WINDOW_SECONDS = 60;
    private static final int REDIS_RETRY_SECONDS = 30;
    private static final String PREFIX = "yunlan:rate:api:";
    private static final DefaultRedisScript<Long> INCREMENT_SCRIPT = new DefaultRedisScript<>(
            "local value = redis.call('INCR', KEYS[1]); "
                    + "if value == 1 then redis.call('EXPIRE', KEYS[1], ARGV[1]); end; "
                    + "return value;", Long.class);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final ClientIpResolver clientIpResolver;
    private final int maxRequests;
    private final Map<String, LocalWindow> localWindows = new ConcurrentHashMap<>();
    private final AtomicLong redisRetryAfter = new AtomicLong();

    public ApiRateLimitFilter(StringRedisTemplate redisTemplate, ObjectMapper objectMapper,
                              ClientIpResolver clientIpResolver,
                              @Value("${yunlan.rate-limit.api-per-minute:600}") int maxRequests) {
        if (maxRequests < 60 || maxRequests > 10000) {
            throw new IllegalArgumentException("API_RATE_LIMIT_PER_MINUTE 必须在 60 到 10000 之间");
        }
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.clientIpResolver = clientIpResolver;
        this.maxRequests = maxRequests;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/")
                || "OPTIONS".equalsIgnoreCase(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!tryAcquire(clientIpResolver.resolve(request))) {
            response.setStatus(429);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setHeader("Retry-After", String.valueOf(WINDOW_SECONDS));
            objectMapper.writeValue(response.getWriter(), Result.fail(429, "请求过于频繁，请稍后重试"));
            return;
        }
        filterChain.doFilter(request, response);
    }

    boolean tryAcquire(String clientAddress) {
        long now = Instant.now().getEpochSecond();
        long window = now / WINDOW_SECONDS;
        String key = digest(String.valueOf(clientAddress)) + ":" + window;
        if (now >= redisRetryAfter.get()) {
            try {
                Long count = redisTemplate.execute(INCREMENT_SCRIPT, List.of(PREFIX + key),
                        String.valueOf(WINDOW_SECONDS + 5));
                redisRetryAfter.set(0);
                return count == null || count <= maxRequests;
            } catch (Exception e) {
                redisRetryAfter.set(now + REDIS_RETRY_SECONDS);
                log.warn("API 限流访问 Redis 失败，未来 {} 秒使用本机兜底: {}",
                        REDIS_RETRY_SECONDS, e.getMessage());
            }
        }
        LocalWindow current = localWindows.compute(key, (ignored, existing) -> {
            if (existing == null) {
                return new LocalWindow(1, window);
            }
            return new LocalWindow(existing.count() + 1, window);
        });
        if (localWindows.size() > 10000) {
            localWindows.entrySet().removeIf(entry -> entry.getValue().window() < window);
        }
        return current.count() <= maxRequests;
    }

    private String digest(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("无法构建 API 限流键", e);
        }
    }

    private record LocalWindow(int count, long window) {
    }
}
