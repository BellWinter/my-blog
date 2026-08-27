package com.bellwinter.blog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文章（对应 posts 表）
 */
@Data
@TableName("posts")
public class Post {

    @TableId(type = IdType.AUTO)
    private Integer id;

    /** URL 标识 */
    private String slug;

    private String title;

    /** 摘要 */
    private String excerpt;

    /** 正文 HTML */
    private String content;

    /** 封面图 URL */
    private String coverImage;

    /** draft / published / archived */
    private String status;

    private Integer categoryId;

    private Integer authorId;

    /** 浏览量 */
    private Integer views;

    /** 是否精选 1=是 0=否 */
    private Integer isFeatured;

    private LocalDateTime publishedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
