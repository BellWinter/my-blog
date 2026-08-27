package com.bellwinter.blog.security;

import com.bellwinter.blog.utils.RedisCache;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * JWT 认证过滤器
 * 从 Authorization: Bearer 头解析 token，校验黑名单，构建 LoginUser 放入 SecurityContext
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String BLACKLIST_KEY_PREFIX = "auth:blacklist:";

    private final JwtTokenProvider jwtTokenProvider;
    private final RedisCache redisCache;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = resolveToken(request);

        if (StringUtils.hasText(token)) {
            Claims claims = jwtTokenProvider.parseToken(token);

            // token 有效且未被登出拉黑
            if (claims != null && !redisCache.hasKey(BLACKLIST_KEY_PREFIX + token)) {
                String subject = claims.getSubject();
                String username = claims.get("username", String.class);
                String type = claims.get("type", String.class);
                Integer userId = "anonymous".equals(type) ? null : Integer.valueOf(subject);

                List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                if ("admin".equals(type)) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
                }
                authorities.add(new SimpleGrantedAuthority("ROLE_VISITOR"));

                LoginUser loginUser = new LoginUser(userId, username, type, null,
                        new ArrayList<>(authorities));

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }

    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
