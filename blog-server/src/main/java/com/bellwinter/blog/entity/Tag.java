package com.bellwinter.blog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 标签（对应 tags 表）
 */
@Data
@TableName("tags")
public class Tag {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private String slug;

    private String name;

    private LocalDateTime createdAt;

    /**
     * 文章数（非数据库字段，由 SQL 子查询填充）
     */
    @TableField(exist = false)
    private Integer postCount;
}
