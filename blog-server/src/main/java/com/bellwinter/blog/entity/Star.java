package com.bellwinter.blog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 访客点亮星星（对应 stars 表）
 * 每个 IP 只能点亮一次（UNIQUE KEY uk_ip 数据库层兜底）
 * 星星坐标由 IP 哈希生成，固定不变
 */
@Data
@TableName("stars")
public class Star {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 访客 IP（IPv4/IPv6），不对外展示 */
    private String ip;

    /** 星星 x 坐标百分比 0-100 */
    private Double x;

    /** 星星 y 坐标百分比 0-100 */
    private Double y;

    private LocalDateTime createdAt;
}
