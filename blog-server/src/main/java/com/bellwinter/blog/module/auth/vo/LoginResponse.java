package com.bellwinter.blog.module.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * 登录响应
 */
@Schema(description = "登录响应")
@Data
@Builder
public class LoginResponse {

    @Schema(description = "JWT token")
    private String token;

    @Schema(description = "token 类型", example = "Bearer")
    private String tokenType;

    @Schema(description = "有效期（秒）")
    private Long expiresIn;

    @Schema(description = "用户信息")
    private UserInfo user;

    @Schema(description = "用户信息")
    @Data
    @Builder
    public static class UserInfo {
        private Integer id;
        private String username;
        private String nickname;
        private String role;
        private String type;
        private Integer visitCount;
        private String lastLoginAt;
        @Schema(description = "是否首次注册的新访客")
        private Boolean isNewUser;
    }
}
