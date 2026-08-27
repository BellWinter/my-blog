package com.bellwinter.blog.module.admin.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class AdminPostRequest {

    @NotBlank(message = "标题不能为空")
    private String title;

    @NotBlank(message = "slug 不能为空")
    private String slug;

    @NotBlank(message = "内容不能为空")
    private String content;

    private String excerpt;
    private String coverImage;
    private String status = "draft";
    private Integer categoryId;
    private Integer isFeatured = 0;
    private List<Integer> tagIds;
}
