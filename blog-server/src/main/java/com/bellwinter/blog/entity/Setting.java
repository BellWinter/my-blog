package com.bellwinter.blog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 站点设置（对应 settings 表，KV 结构）
 * key 为主键，value 为文本
 */
@Data
@TableName("settings")
public class Setting {

    @TableId(type = IdType.INPUT, value = "`key`")
    private String key;

    @TableField("`value`")
    private String value;

    private LocalDateTime updatedAt;
}
