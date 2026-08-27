package com.bellwinter.blog.module.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bellwinter.blog.common.exception.BusinessException;
import com.bellwinter.blog.entity.AnonymousAccessLog;
import com.bellwinter.blog.entity.User;
import com.bellwinter.blog.entity.VisitorAccessLog;
import com.bellwinter.blog.entity.VisitorUser;
import com.bellwinter.blog.mapper.AnonymousAccessLogMapper;
import com.bellwinter.blog.mapper.UserMapper;
import com.bellwinter.blog.mapper.VisitorAccessLogMapper;
import com.bellwinter.blog.mapper.VisitorUserMapper;
import com.bellwinter.blog.module.auth.dto.AdminLoginRequest;
import com.bellwinter.blog.module.auth.dto.VisitorLoginRequest;
import com.bellwinter.blog.module.auth.service.AuthService;
import com.bellwinter.blog.module.auth.vo.LoginResponse;
import com.bellwinter.blog.security.JwtTokenProvider;
import com.bellwinter.blog.security.JwtAuthenticationFilter;
import com.bellwinter.blog.utils.RedisCache;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 账号连续失败阈值：达到后锁定 */
    private static final int USER_FAIL_LIMIT = 5;
    /** IP 连续失败阈值：达到后封禁 */
    private static final int IP_FAIL_LIMIT = 20;
    /** 锁定/封禁时长（分钟） */
    private static final long BLOCK_MINUTES = 15;
    /** 失败计数 key 前缀 */
    private static final String FAIL_IP_PREFIX = "login:fail:ip:";
    private static final String FAIL_USER_PREFIX = "login:fail:user:";
    private static final String BLOCK_IP_PREFIX = "login:block:ip:";
    private static final String BLOCK_USER_PREFIX = "login:block:user:";

    private final VisitorUserMapper visitorUserMapper;
    private final VisitorAccessLogMapper visitorAccessLogMapper;
    private final AnonymousAccessLogMapper anonymousAccessLogMapper;
    private final UserMapper userMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final RedisCache redisCache;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse visitorLogin(VisitorLoginRequest request, String ip, String userAgent) {
        String username = request.getUsername().trim();
        LocalDateTime now = LocalDateTime.now();

        VisitorUser visitor = visitorUserMapper.selectOne(
                new LambdaQueryWrapper<VisitorUser>().eq(VisitorUser::getUsername, username));

        boolean isNewUser = visitor == null;
        if (isNewUser) {
            // 首次访问：自动注册访客账号
            visitor = new VisitorUser();
            visitor.setUsername(username);
            visitor.setNickname(username);
            visitor.setVisitCount(1);
            visitor.setLastLoginAt(now);
            visitorUserMapper.insert(visitor);
        } else {
            // 老访客：更新访问次数与最后登录时间
            visitor.setVisitCount(visitor.getVisitCount() + 1);
            visitor.setLastLoginAt(now);
            visitorUserMapper.updateById(visitor);
        }

        VisitorAccessLog accessLog = new VisitorAccessLog();
        accessLog.setUsername(username);
        accessLog.setIp(ip == null ? "" : ip.substring(0, Math.min(ip.length(), 64)));
        String safeUserAgent = userAgent == null ? "" : userAgent;
        accessLog.setUserAgent(safeUserAgent.substring(0, Math.min(safeUserAgent.length(), 500)));
        accessLog.setLogTime(now);
        visitorAccessLogMapper.insert(accessLog);

        String token = jwtTokenProvider.createToken(visitor.getId(), visitor.getUsername(), "visitor");

        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getExpirationMs() / 1000)
                .user(LoginResponse.UserInfo.builder()
                        .id(visitor.getId())
                        .username(visitor.getUsername())
                        .nickname(visitor.getNickname())
                        .type("visitor")
                        .visitCount(visitor.getVisitCount())
                        .lastLoginAt(now.format(TIME_FORMATTER))
                        .isNewUser(isNewUser)
                        .build())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse anonymousEnter(String ip, String userAgent) {
        LocalDateTime now = LocalDateTime.now();
        String sessionId = java.util.UUID.randomUUID().toString().replace("-", "");
        String safeIp = ip == null ? "" : ip.substring(0, Math.min(ip.length(), 64));
        String safeUserAgent = userAgent == null ? "" : userAgent.substring(0, Math.min(userAgent.length(), 500));

        AnonymousAccessLog accessLog = new AnonymousAccessLog();
        accessLog.setSessionId(sessionId);
        accessLog.setIp(safeIp);
        accessLog.setUserAgent(safeUserAgent);
        accessLog.setBrowser(parseBrowser(safeUserAgent));
        accessLog.setDevice(parseDevice(safeUserAgent));
        accessLog.setVisitTime(now);
        anonymousAccessLogMapper.insert(accessLog);

        String token = jwtTokenProvider.createAnonymousToken(sessionId);
        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getExpirationMs() / 1000)
                .user(LoginResponse.UserInfo.builder()
                        .id(null)
                        .username("")
                        .nickname("")
                        .type("anonymous")
                        .visitCount(1)
                        .lastLoginAt(now.format(TIME_FORMATTER))
                        .isNewUser(true)
                        .build())
                .build();
    }

    private String parseBrowser(String userAgent) {
        if (userAgent.contains("Edg/")) return "Microsoft Edge";
        if (userAgent.contains("Chrome/") && !userAgent.contains("Edg/")) return "Google Chrome";
        if (userAgent.contains("Firefox/")) return "Mozilla Firefox";
        if (userAgent.contains("Safari/") && !userAgent.contains("Chrome/")) return "Safari";
        if (userAgent.contains("OPR/") || userAgent.contains("Opera")) return "Opera";
        return "Unknown";
    }

    private String parseDevice(String userAgent) {
        if (userAgent.contains("iPhone")) return "iPhone / iOS";
        if (userAgent.contains("iPad")) return "iPad / iPadOS";
        if (userAgent.contains("Android")) return "Android";
        if (userAgent.contains("Windows")) return "Windows";
        if (userAgent.contains("Mac OS X")) return "macOS";
        if (userAgent.contains("Linux")) return "Linux";
        return "Unknown";
    }

    @Override
    public LoginResponse adminLogin(AdminLoginRequest request, String ip) {
        String username = request.getUsername().trim();
        String safeIp = ip == null ? "" : ip;

        // 1. IP 封禁检查（防爆破：某 IP 连续失败过多直接封）
        String ipBlockKey = BLOCK_IP_PREFIX + safeIp;
        if (!safeIp.isEmpty() && redisCache.hasKey(ipBlockKey)) {
            throw new BusinessException(429, "尝试次数过多，IP 已被临时封禁，请 " + BLOCK_MINUTES + " 分钟后再试");
        }
        // 2. 账号锁定检查（防撞库：admin 账号连续失败过多锁定）
        String userBlockKey = BLOCK_USER_PREFIX + username;
        if (redisCache.hasKey(userBlockKey)) {
            throw new BusinessException(429, "尝试次数过多，账号已被临时锁定，请 " + BLOCK_MINUTES + " 分钟后再试");
        }

        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));

        if (user == null || user.getStatus() != 1
                || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            // 3. 失败：IP 与账号分别计数，达到阈值触发封禁/锁定
            long ipFails = recordFail(FAIL_IP_PREFIX + safeIp);
            long userFails = recordFail(FAIL_USER_PREFIX + username);
            if (ipFails >= IP_FAIL_LIMIT) {
                redisCache.set(ipBlockKey, "1", BLOCK_MINUTES, TimeUnit.MINUTES);
                redisCache.delete(FAIL_IP_PREFIX + safeIp);
            }
            if (userFails >= USER_FAIL_LIMIT) {
                redisCache.set(userBlockKey, "1", BLOCK_MINUTES, TimeUnit.MINUTES);
                redisCache.delete(FAIL_USER_PREFIX + username);
            }
            throw new BusinessException(401, "用户名或密码错误");
        }

        // 4. 登录成功：清除失败计数
        redisCache.delete(FAIL_IP_PREFIX + safeIp);
        redisCache.delete(FAIL_USER_PREFIX + username);

        String token = jwtTokenProvider.createToken(user.getId(), user.getUsername(), "admin");

        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getExpirationMs() / 1000)
                .user(LoginResponse.UserInfo.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .nickname(user.getDisplayName())
                        .role(user.getRole())
                        .type("admin")
                        .build())
                .build();
    }

    /** 记录一次失败并返回累计次数；首次失败时设置 TTL 保证计数自动过期 */
    private long recordFail(String key) {
        Long count = redisCache.increment(key, 1);
        if (count != null && count == 1) {
            redisCache.expire(key, BLOCK_MINUTES, TimeUnit.MINUTES);
        }
        return count == null ? 0 : count;
    }

    @Override
    public void logout(String token) {
        Claims claims = jwtTokenProvider.parseToken(token);
        if (claims == null) {
            return;
        }
        // 加入黑名单，TTL 与 token 剩余有效期一致（到期自动清除，不占用 Redis 内存）
        long remainingMs = jwtTokenProvider.getRemainingMs(claims);
        if (remainingMs > 0) {
            redisCache.set(JwtAuthenticationFilter.BLACKLIST_KEY_PREFIX + token,
                    "1", remainingMs, TimeUnit.MILLISECONDS);
        }
    }
}
