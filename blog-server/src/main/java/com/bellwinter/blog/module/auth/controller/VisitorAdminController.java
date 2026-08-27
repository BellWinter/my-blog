package com.bellwinter.blog.module.auth.controller;

import com.bellwinter.blog.common.PageResult;
import com.bellwinter.blog.common.Result;
import com.bellwinter.blog.module.auth.vo.AnonymousAccessLogSummary;
import com.bellwinter.blog.module.auth.vo.VisitTrendPoint;
import com.bellwinter.blog.module.auth.service.VisitorAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class VisitorAdminController {

    private final VisitorAdminService visitorAdminService;

    @GetMapping("/access-logs")
    public Result<PageResult<AnonymousAccessLogSummary>> accessLogs(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam(required = false) String ip) {
        return Result.success(visitorAdminService.listAnonymousAccessLogs(page, size, ip));
    }

    /** 访问量趋势（近 N 天，默认 7，最大 90），用于后台折线图 */
    @GetMapping("/access-trend")
    public Result<List<VisitTrendPoint>> accessTrend(
            @RequestParam(defaultValue = "7") int days) {
        return Result.success(visitorAdminService.visitTrend(days));
    }
}
