package com.bellwinter.blog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("anonymous_access_logs")
public class AnonymousAccessLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String sessionId;
    private String ip;
    private String userAgent;
    private String browser;
    private String device;
    private LocalDateTime visitTime;
}
