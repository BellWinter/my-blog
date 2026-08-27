package com.bellwinter.blog.module.auth.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AnonymousAccessLogVO {
    private String ip;
    private Long visitCount;
    private LocalDateTime firstVisitTime;
    private LocalDateTime lastVisitTime;
    private String browser;
    private String device;
    private String userAgent;
}
