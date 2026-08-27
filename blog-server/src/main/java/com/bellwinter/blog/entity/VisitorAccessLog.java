package com.bellwinter.blog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("visitor_access_logs")
public class VisitorAccessLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;
    private String ip;
    private String userAgent;
    private LocalDateTime logTime;
}
