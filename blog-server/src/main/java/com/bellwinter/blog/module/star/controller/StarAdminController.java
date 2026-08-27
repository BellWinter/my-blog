package com.bellwinter.blog.module.star.controller;

import com.bellwinter.blog.common.PageResult;
import com.bellwinter.blog.common.Result;
import com.bellwinter.blog.module.star.service.StarService;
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
 * 星空足迹管理端接口（/api/admin/** 保护，需 ROLE_ADMIN）
 */
@Tag(name = "星空足迹管理")
@RestController
@RequestMapping("/api/admin/stars")
@RequiredArgsConstructor
public class StarAdminController {

    private final StarService starService;

    @Operation(summary = "星星分页（管理端，含点亮者 IP）")
    @GetMapping
    public Result<PageResult<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size) {
        return Result.success(starService.listStarsAdmin(page, size));
    }

    @Operation(summary = "删除一颗星")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        starService.deleteStar(id);
        return Result.success();
    }
}
