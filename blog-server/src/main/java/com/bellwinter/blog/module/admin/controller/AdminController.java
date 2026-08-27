package com.bellwinter.blog.module.admin.controller;

import com.bellwinter.blog.common.PageResult;
import com.bellwinter.blog.common.Result;
import com.bellwinter.blog.entity.Category;
import com.bellwinter.blog.entity.Post;
import com.bellwinter.blog.entity.Tag;
import com.bellwinter.blog.module.admin.dto.AdminPostRequest;
import com.bellwinter.blog.module.admin.dto.SettingsForm;
import com.bellwinter.blog.module.admin.service.AdminService;
import com.bellwinter.blog.security.LoginUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() { return Result.success(adminService.stats()); }

    @GetMapping("/posts")
    public Result<PageResult<Post>> posts(@RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        return Result.success(adminService.posts(page, size, status, keyword));
    }

    @GetMapping("/posts/{id}")
    public Result<Map<String, Object>> post(@PathVariable Integer id) { return Result.success(adminService.post(id)); }

    @PostMapping("/posts")
    public Result<Post> createPost(@Valid @RequestBody AdminPostRequest request,
            @AuthenticationPrincipal LoginUser user) {
        return Result.success(adminService.createPost(request, user.getUserId()));
    }

    @PutMapping("/posts/{id}")
    public Result<Post> updatePost(@PathVariable Integer id, @Valid @RequestBody AdminPostRequest request) {
        return Result.success(adminService.updatePost(id, request));
    }

    @DeleteMapping("/posts/{id}")
    public Result<Void> deletePost(@PathVariable Integer id) { adminService.deletePost(id); return Result.success(); }

    @GetMapping("/categories")
    public Result<List<Category>> categories() { return Result.success(adminService.categories()); }

    @PostMapping("/categories")
    public Result<Category> createCategory(@RequestBody Category input) { return Result.success(adminService.saveCategory(null, input)); }

    @PutMapping("/categories/{id}")
    public Result<Category> updateCategory(@PathVariable Integer id, @RequestBody Category input) {
        return Result.success(adminService.saveCategory(id, input));
    }

    @DeleteMapping("/categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Integer id) { adminService.deleteCategory(id); return Result.success(); }

    @GetMapping("/tags")
    public Result<List<Map<String, Object>>> tags() { return Result.success(adminService.tags()); }

    @PostMapping("/tags")
    public Result<Tag> createTag(@RequestBody Tag input) { return Result.success(adminService.saveTag(null, input)); }

    @PutMapping("/tags/{id}")
    public Result<Tag> updateTag(@PathVariable Integer id, @RequestBody Tag input) {
        return Result.success(adminService.saveTag(id, input));
    }

    @DeleteMapping("/tags/{id}")
    public Result<Void> deleteTag(@PathVariable Integer id) { adminService.deleteTag(id); return Result.success(); }

    @GetMapping("/settings")
    public Result<Map<String, String>> getSettings() { return Result.success(adminService.getSettings()); }

    @PutMapping("/settings")
    public Result<Void> updateSettings(@RequestBody SettingsForm form) {
        adminService.updateSettings(form);
        return Result.success();
    }
}
