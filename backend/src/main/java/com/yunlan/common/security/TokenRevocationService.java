package com.yunlan.common.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** JWT 主动撤销列表。Redis 为跨实例数据源，本机表在 Redis 短暂故障时兜底。 */
@Slf4j
@Service
public class TokenRevocationService {

    private static final String PREFIX = "yunlan:auth:revoked:";
    private final StringRedisTemplate redisTemplate;
    private final Map<String, Instant> localRevoked = new ConcurrentHashMap<>();

    public TokenRevocationService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void revoke(JwtUtil.ParsedToken token) {
        if (token == null || token.tokenId() == null || token.expiresAt() == null) {
            return;
        }
        Instant expiresAt = token.expiresAt().toInstant();
        Duration ttl = Duration.between(Instant.now(), expiresAt);
        if (ttl.isNegative() || ttl.isZero()) {
            return;
        }
        localRevoked.put(token.tokenId(), expiresAt);
        try {
            redisTemplate.opsForValue().set(PREFIX + token.tokenId(), "1", ttl);
        } catch (Exception e) {
            log.warn("JWT 撤销状态写入 Redis 失败，当前实例使用本机兜底: {}", e.getMessage());
        }
    }

    public boolean isRevoked(String tokenId) {
        if (tokenId == null) {
            return true;
        }
        Instant localExpiry = localRevoked.get(tokenId);
        if (localExpiry != null) {
            if (localExpiry.isAfter(Instant.now())) {
                return true;
            }
            localRevoked.remove(tokenId);
        }
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(PREFIX + tokenId));
        } catch (Exception e) {
            log.warn("JWT 撤销状态读取 Redis 失败: {}", e.getMessage());
            return false;
        }
    }
}
