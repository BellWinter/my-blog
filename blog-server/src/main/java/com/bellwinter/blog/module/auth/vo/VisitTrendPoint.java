package com.bellwinter.blog.module.auth.vo;

import lombok.Data;

/** 访问量按天统计（用于后台趋势图） */
@Data
public class VisitTrendPoint {
    /** 日期 yyyy-MM-dd */
    private String date;
    /** 当日访问次数（含访客 + 匿名） */
    private Long count;
}
