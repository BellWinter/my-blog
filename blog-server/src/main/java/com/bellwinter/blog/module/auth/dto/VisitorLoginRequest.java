package com.bellwinter.blog.module.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 访客登录请求
 */
@Schema(description = "访客登录请求")
@Data
public class VisitorLoginRequest {

    @Schema(description = "用户名", example = "张三")
    @NotBlank(message = "请输入用户名")
    @Size(max = 60, message = "用户名最长 60 个字符")
    private String username;
}
