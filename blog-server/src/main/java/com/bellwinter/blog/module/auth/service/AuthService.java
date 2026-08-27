package com.bellwinter.blog.module.auth.service;

import com.bellwinter.blog.module.auth.dto.AdminLoginRequest;
import com.bellwinter.blog.module.auth.dto.VisitorLoginRequest;
import com.bellwinter.blog.module.auth.vo.LoginResponse;

/**
 * 认证服务
 */
public interface AuthService {

    /**
     * 访客登录：用户名不存在则自动注册，存在则更新访问次数与最后登录时间
     */
    LoginResponse visitorLogin(VisitorLoginRequest request, String ip, String userAgent);

    /** 匿名进入博客：创建一次匿名会话并写入访问日志。 */
    LoginResponse anonymousEnter(String ip, String userAgent);

    /**
     * 管理员登录：用户名 + 密码（bcrypt 校验），带 IP 用于防爆破封禁
     */
    LoginResponse adminLogin(AdminLoginRequest request, String ip);

    /**
     * 登出：将 token 加入 Redis 黑名单直至其自然过期
     */
    void logout(String token);
}
