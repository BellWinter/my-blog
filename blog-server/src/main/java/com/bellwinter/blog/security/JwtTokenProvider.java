package com.bellwinter.blog.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;

/**
 * JWT 签发与解析
 * 密钥处理：对配置的 secret 做 SHA-256，保证任意长度 secret 都满足 HS256 要求
 */
@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;
    private final long expirationMs;

    public JwtTokenProvider(
            @Value("${blog.jwt.secret}") String secret,
            @Value("${blog.jwt.expiration}") long expirationMs) {
        this.secretKey = Keys.hmacShaKeyFor(sha256(secret));
        this.expirationMs = expirationMs;
    }

    /** 签发管理员或旧访客 token：sub=userId，附加 username 与 type。 */
    public String createToken(Integer userId, String username, String type) {
        return createToken(String.valueOf(userId), username, type);
    }

    /** 签发匿名 token：sub 使用随机 sessionId，不写入用户名。 */
    public String createAnonymousToken(String sessionId) {
        return createToken(sessionId, "", "anonymous");
    }

    private String createToken(String subject, String username, String type) {
        Date now = new Date();
        return Jwts.builder()
                .subject(subject)
                .claim("username", username)
                .claim("type", type)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMs))
                .signWith(secretKey)
                .compact();
    }

    /** 解析并校验 token，失败返回 null */
    public Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    /** token 剩余有效毫秒数（用于黑名单 TTL） */
    public long getRemainingMs(Claims claims) {
        return Math.max(0, claims.getExpiration().getTime() - System.currentTimeMillis());
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    private static byte[] sha256(String input) {
        try {
            return MessageDigest.getInstance("SHA-256")
                    .digest(input.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
