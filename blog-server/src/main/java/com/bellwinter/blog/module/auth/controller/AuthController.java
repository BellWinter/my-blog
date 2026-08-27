package com.bellwinter.blog.module.auth.controller;

import com.bellwinter.blog.common.Result;
import com.bellwinter.blog.module.auth.dto.AdminLoginRequest;
import com.bellwinter.blog.module.auth.dto.VisitorLoginRequest;
import com.bellwinter.blog.module.auth.service.AuthService;
import com.bellwinter.blog.module.auth.vo.LoginResponse;
import com.bellwinter.blog.security.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 认证接口（访客 / 管理员 双体系）
 */
@Tag(name = "认证模块")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "访客登录（不存在自动注册）")
    @PostMapping("/visitor/login")
    public Result<LoginResponse> visitorLogin(@Valid @RequestBody VisitorLoginRequest request,
            HttpServletRequest httpRequest) {
        return Result.success(authService.visitorLogin(request, resolveClientIp(httpRequest),
                httpRequest.getHeader("User-Agent")));
    }

    @Operation(summary = "匿名进入博客")
    @PostMapping("/visitor/enter")
    public Result<LoginResponse> anonymousEnter(HttpServletRequest httpRequest) {
        return Result.success(authService.anonymousEnter(resolveClientIp(httpRequest),
                httpRequest.getHeader("User-Agent")));
    }

    @Operation(summary = "管理员登录")
    @PostMapping("/admin/login")
    public Result<LoginResponse> adminLogin(@Valid @RequestBody AdminLoginRequest request,
            HttpServletRequest httpRequest) {
        return Result.success(authService.adminLogin(request, resolveClientIp(httpRequest)));
    }

    @Operation(summary = "登出（token 加入黑名单）")
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String token = resolveToken(request);
        if (StringUtils.hasText(token)) {
            authService.logout(token);
        }
        return Result.success();
    }

    @Operation(summary = "当前登录人信息")
    @GetMapping("/me")
    public Result<Map<String, Object>> me(@AuthenticationPrincipal LoginUser loginUser) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", loginUser.getUserId());
        data.put("username", loginUser.getUsername());
        data.put("type", loginUser.getType());
        return Result.success(data);
    }

    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        return StringUtils.hasText(header) && header.startsWith("Bearer ")
                ? header.substring(7) : null;
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwardedFor)) {
            return forwardedFor.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        return StringUtils.hasText(realIp) ? realIp.trim() : request.getRemoteAddr();
    }
}
