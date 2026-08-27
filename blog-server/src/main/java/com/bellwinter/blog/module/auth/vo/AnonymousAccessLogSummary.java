package com.bellwinter.blog.module.auth.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AnonymousAccessLogSummary {
    private String ip;
    private Long visitCount;
    private LocalDateTime firstVisitTime;
    private LocalDateTime lastVisitTime;
    private String browser;
    private String device;
    private String userAgent;
}
