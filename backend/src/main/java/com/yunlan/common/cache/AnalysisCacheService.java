package com.yunlan.common.cache;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yunlan.common.datapermission.DataPermissionCondition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

/**
 * 分析结果缓存：
 * 1. Key 必须携带权限摘要，不同数据权限绝不共享缓存
 * 2. Redis 任何异常直接回源查库，只记 WARN，绝不影响主链路
 * 3. TTL 加随机抖动防雪崩
 */
@Slf4j
@Service
public class AnalysisCacheService {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public AnalysisCacheService(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public <T> T getOrLoad(String module, String api, DataPermissionCondition p,
                           Object query, Class<T> type, Duration ttl, Supplier<T> loader) {
        String key = buildKey(module, api, p, query);
        try {
            String cached = redisTemplate.opsForValue().get(key);
            if (cached != null) {
                return objectMapper.readValue(cached, type);
            }
        } catch (Exception e) {
            log.warn("缓存读取失败，回源查询: {}", e.getMessage());
        }
        T value = loader.get();
        try {
            long jitter = ThreadLocalRandom.current().nextLong(ttl.toSeconds() / 5 + 1);
            redisTemplate.opsForValue().set(key, objectMapper.writeValueAsString(value),
                    ttl.plusSeconds(jitter));
        } catch (Exception e) {
            log.warn("缓存写入失败: {}", e.getMessage());
        }
        return value;
    }

    /**
     * 清空全部分析缓存（导入/汇总重算成功后调用，保证看板立即反映新数据）。
     * 用 SCAN 而非 KEYS，避免大 key 空间阻塞；Redis 异常静默降级。
     */
    public void evictAll() {
        try {
            var keys = redisTemplate.execute((org.springframework.data.redis.core.RedisCallback<java.util.Set<String>>) connection -> {
                java.util.Set<String> result = new java.util.HashSet<>();
                try (var cursor = connection.keyCommands().scan(
                        org.springframework.data.redis.core.ScanOptions.scanOptions()
                                .match("analysis:*").count(500).build())) {
                    while (cursor.hasNext()) {
                        result.add(new String(cursor.next(), java.nio.charset.StandardCharsets.UTF_8));
                    }
                }
                return result;
            });
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.info("分析缓存已清理 {} 个 key", keys.size());
            }
        } catch (Exception e) {
            log.warn("分析缓存清理失败（不影响主流程）: {}", e.getMessage());
        }
    }

    private String buildKey(String module, String api, DataPermissionCondition p, Object query) {
        String permission = Boolean.TRUE.equals(p.getAllData())
                ? "all"
                : "u=" + p.getUserId() + ";s=" + p.getDataScope()
                  + ";d=" + p.getDeptIds() + ";su=" + p.getSalesUserIds();
        return "analysis:" + module + ":" + api + ":p" + sha256(permission)
                + ":q" + sha256(serialize(query));
    }

    private String serialize(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return String.valueOf(value);
        }
    }

    private String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("JVM 不支持 SHA-256", e);
        }
    }
}
