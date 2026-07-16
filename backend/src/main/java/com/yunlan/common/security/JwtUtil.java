package com.yunlan.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtil {

    private final SecretKey key;
    private final long expireMillis;

    public JwtUtil(@Value("${yunlan.jwt.secret}") String secret,
                   @Value("${yunlan.jwt.expire-hours}") long expireHours) {
        if (secret == null || secret.length() < 32) {
            throw new IllegalArgumentException("JWT_SECRET 至少需要 32 个字符");
        }
        if (expireHours < 1 || expireHours > 24) {
            throw new IllegalArgumentException("JWT_EXPIRE_HOURS 必须在 1 到 24 小时之间");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireMillis = expireHours * 3600_000L;
    }

    public String createToken(Long userId, String username, int tokenVersion) {
        Date now = new Date();
        return Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .setSubject(String.valueOf(userId))
                .claim("username", username)
                .claim("ver", tokenVersion)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + expireMillis))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /** 测试和非浏览器客户端兼容入口。 */
    public String createToken(Long userId, String username) {
        return createToken(userId, username, 0);
    }

    /** 解析失败或过期返回 null */
    public Long parseUserId(String token) {
        ParsedToken parsed = parseToken(token);
        return parsed == null ? null : parsed.userId();
    }

    /** 完整解析令牌，供鉴权和主动撤销使用。 */
    public ParsedToken parseToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder().setSigningKey(key).build()
                    .parseClaimsJws(token).getBody();
            Integer version = claims.get("ver", Integer.class);
            return new ParsedToken(Long.valueOf(claims.getSubject()), claims.getId(), claims.getExpiration(),
                    version == null ? 0 : version);
        } catch (Exception e) {
            return null;
        }
    }

    public record ParsedToken(Long userId, String tokenId, Date expiresAt, int tokenVersion) {
    }
}
