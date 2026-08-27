package com.bellwinter.blog.module.guestbook.controller;

import com.bellwinter.blog.common.PageResult;
import com.bellwinter.blog.common.Result;
import com.bellwinter.blog.module.guestbook.service.GuestbookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 时空留言管理端接口（/api/admin/** 保护，需 ROLE_ADMIN）
 */
@Tag(name = "时空留言管理")
@RestController
@RequestMapping("/api/admin/guestbook")
@RequiredArgsConstructor
public class AdminGuestbookController {

    private final GuestbookService guestbookService;

    @Operation(summary = "留言分页（管理端，含发布者 IP）")
    @GetMapping("/messages")
    public Result<PageResult<Map<String, Object>>> messages(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size) {
        return Result.success(guestbookService.listMessagesAdmin(page, size));
    }

    @Operation(summary = "删除留言")
    @DeleteMapping("/messages/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        guestbookService.deleteMessage(id);
        return Result.success();
    }
}
