package com.bellwinter.blog.module.star.controller;

import com.bellwinter.blog.common.Result;
import com.bellwinter.blog.module.star.service.StarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 星空足迹 · 访客点亮（匿名放行，无需登录）
 * - GET  /api/stars      所有已点亮星星 + 总数
 * - POST /api/stars/light 点亮一颗星（每 IP 仅一次）
 * - GET  /api/stars/my   当前 IP 是否已点亮 + 我的星坐标
 */
@Tag(name = "星空足迹")
@RestController
@RequestMapping("/api/stars")
@RequiredArgsConstructor
public class StarController {

    private final StarService starService;

    @Operation(summary = "星星列表（缓存1小时）")
    @GetMapping
    public Result<Map<String, Object>> list() {
        return Result.success(starService.listStars());
    }

    @Operation(summary = "点亮一颗星（每 IP 一次）")
    @PostMapping("/light")
    public Result<Map<String, Object>> light(HttpServletRequest request) {
        return Result.success(starService.lightStar(resolveClientIp(request)));
    }

    @Operation(summary = "我的星（是否已点亮 + 坐标）")
    @GetMapping("/my")
    public Result<Map<String, Object>> my(HttpServletRequest request) {
        return Result.success(starService.myStar(resolveClientIp(request)));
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
