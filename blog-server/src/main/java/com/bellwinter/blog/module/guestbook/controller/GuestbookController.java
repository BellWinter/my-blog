package com.bellwinter.blog.module.guestbook.controller;

import com.bellwinter.blog.common.PageResult;
import com.bellwinter.blog.common.Result;
import com.bellwinter.blog.entity.GuestbookMessage;
import com.bellwinter.blog.entity.GuestbookWord;
import com.bellwinter.blog.module.guestbook.service.GuestbookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 时空留言（匿名放行，无需登录）
 * 注意：仅提供匿名读(列表/词库/状态)与写(发布)接口；
 * 删除留言是管理操作，见 AdminGuestbookController（/api/admin/** 保护）。
 */
@Tag(name = "时空留言")
@RestController
@RequestMapping("/api/guestbook")
@RequiredArgsConstructor
public class GuestbookController {

    private final GuestbookService guestbookService;

    @Operation(summary = "留言列表（倒序）")
    @GetMapping("/messages")
    public Result<PageResult<Map<String, Object>>> messages(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size) {
        return Result.success(guestbookService.listMessages(page, size));
    }

    @Operation(summary = "词库")
    @GetMapping("/words")
    public Result<List<GuestbookWord>> words() {
        return Result.success(guestbookService.listWords());
    }

    @Operation(summary = "发布留言")
    @PostMapping("/messages")
    public Result<GuestbookMessage> post(@RequestBody Map<String, List<String>> body, HttpServletRequest request) {
        List<String> wordIds = body.get("wordIds");
        return Result.success(guestbookService.postMessage(resolveClientIp(request), wordIds));
    }

    @Operation(summary = "我的发布状态（是否可发）")
    @GetMapping("/my-status")
    public Result<Map<String, Object>> myStatus(HttpServletRequest request) {
        return Result.success(guestbookService.myStatus(resolveClientIp(request)));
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
