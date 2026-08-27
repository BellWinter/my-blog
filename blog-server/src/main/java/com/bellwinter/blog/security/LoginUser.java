package com.bellwinter.blog.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * 登录用户主体（管理员与访客统一抽象）
 * 存入 SecurityContext，Controller 可通过 @AuthenticationPrincipal 获取
 */
@Data
@AllArgsConstructor
public class LoginUser implements UserDetails {

    /** 用户 ID（管理员或旧访客 token 使用；匿名会话为空） */
    private Integer userId;

    private String username;

    /** 用户类型：admin / visitor */
    private String type;

    /** 角色（admin 用户专用，如 admin/editor） */
    private String role;

    private List<GrantedAuthority> authorities;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return null;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
