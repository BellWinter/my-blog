package com.bellwinter.blog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 分类（对应 categories 表）
 * 支持父子层级（parent_id）
 */
@Data
@TableName("categories")
public class Category {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private String slug;

    private String name;

    private String description;

    private Integer parentId;

    private Integer sortOrder;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /**
     * 文章数（非数据库字段，由 SQL 子查询填充）
     */
    @TableField(exist = false)
    private Integer postCount;
}
