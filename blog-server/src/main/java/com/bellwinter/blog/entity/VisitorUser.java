package com.bellwinter.blog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 访客用户（对应 visitor_users 表）
 * passwordHash / email 为二期预留字段
 */
@Data
@TableName("visitor_users")
public class VisitorUser {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private String username;

    private String passwordHash;

    private String email;

    private String nickname;

    /** 累计登录次数 */
    private Integer visitCount;

    private LocalDateTime lastLoginAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
