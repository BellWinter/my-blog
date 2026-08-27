package com.bellwinter.blog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 时空留言（对应 guestbook_messages 表）
 * 匿名访客通过词库词组合留言，IP 仅用于限频，不对外展示
 */
@Data
@TableName("guestbook_messages")
public class GuestbookMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 随机 5 位小写字母署名（如 gfgrd） */
    private String alias;

    /** 发布者 IP（仅限频用，不出现在任何对外响应） */
    private String ip;

    /** 留言内容（词库词组合） */
    private String content;

    private LocalDateTime createdAt;
}
