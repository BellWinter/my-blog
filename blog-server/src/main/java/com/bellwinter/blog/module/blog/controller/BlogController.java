package com.bellwinter.blog.module.blog.controller;

import com.bellwinter.blog.common.Result;
import com.bellwinter.blog.module.blog.service.BlogService;
import com.bellwinter.blog.module.blog.vo.PageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 博客公开内容接口
 *
 * 全部接口需访客登录（ROLE_VISITOR）或管理员登录（ROLE_ADMIN）
 * 访客登录后即可浏览文章详情、搜索、查看分类/标签/设置
 */
@Tag(name = "博客公开模块")
@RestController
@RequestMapping("/api/blog")
@RequiredArgsConstructor
public class BlogController {

    private final BlogService blogService;

    @Operation(summary = "文章分页列表")
    @GetMapping("/posts")
    public Result<PageVO<Map<String, Object>>> listPosts(
            @Parameter(description = "页码，默认 1") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页条数，默认 10（最大 50）") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "分类 ID（可选）") @RequestParam(required = false) Integer categoryId,
            @Parameter(description = "标签 slug（可选）") @RequestParam(required = false) String tagSlug) {
        return Result.success(blogService.listPosts(page, size, categoryId, tagSlug));
    }

    @Operation(summary = "文章详情（按 slug，浏览量 +1）")
    @GetMapping("/posts/{slug}")
    public Result<Map<String, Object>> getPost(
            @Parameter(description = "文章 URL 标识") @PathVariable String slug) {
        return Result.success(blogService.getPostBySlug(slug));
    }

    @Operation(summary = "文章标签列表")
    @GetMapping("/posts/{slug}/tags")
    public Result<List<Map<String, Object>>> getPostTags(
            @Parameter(description = "文章 URL 标识") @PathVariable String slug) {
        return Result.success(blogService.getPostTags(slug));
    }

    @Operation(summary = "分类列表（含文章数）")
    @GetMapping("/categories")
    public Result<List<Map<String, Object>>> listCategories() {
        return Result.success(blogService.listCategories());
    }

    @Operation(summary = "标签列表（含文章数）")
    @GetMapping("/tags")
    public Result<List<Map<String, Object>>> listTags() {
        return Result.success(blogService.listTags());
    }

    @Operation(summary = "全文搜索")
    @GetMapping("/search")
    public Result<PageVO<Map<String, Object>>> searchPosts(
            @Parameter(description = "搜索关键词") @RequestParam String keyword,
            @Parameter(description = "页码，默认 1") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页条数，默认 10") @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(blogService.searchPosts(keyword, page, size));
    }

    @Operation(summary = "站点设置（KV 合并为对象）")
    @GetMapping("/settings")
    public Result<Map<String, String>> getSettings() {
        return Result.success(blogService.getSettings());
    }

    @Operation(summary = "站点统计（文章总量/今日访客/总访客，Redis 缓存 5min）")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        return Result.success(blogService.getStats());
    }
}
