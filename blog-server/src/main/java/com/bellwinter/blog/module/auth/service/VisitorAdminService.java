package com.bellwinter.blog.module.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bellwinter.blog.common.PageResult;
import com.bellwinter.blog.entity.VisitorAccessLog;
import com.bellwinter.blog.module.auth.vo.AnonymousAccessLogSummary;
import com.bellwinter.blog.module.auth.vo.VisitTrendPoint;
import com.bellwinter.blog.mapper.AnonymousAccessLogMapper;
import com.bellwinter.blog.mapper.VisitorAccessLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class VisitorAdminService {

    private final VisitorAccessLogMapper accessLogMapper;
    private final AnonymousAccessLogMapper anonymousAccessLogMapper;

    /** 访问量趋势：返回连续 N 天（含当天，无数据日期补 0） */
    public List<VisitTrendPoint> visitTrend(int days) {
        int span = Math.max(1, Math.min(days, 90));
        List<VisitTrendPoint> rows = anonymousAccessLogMapper.selectDailyTrend(span);
        Map<String, Long> byDate = new HashMap<>();
        for (VisitTrendPoint p : rows) {
            byDate.put(p.getDate(), p.getCount());
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        List<VisitTrendPoint> result = new ArrayList<>(span);
        for (int i = span - 1; i >= 0; i--) {
            String d = LocalDate.now().minusDays(i).format(fmt);
            VisitTrendPoint p = new VisitTrendPoint();
            p.setDate(d);
            p.setCount(byDate.getOrDefault(d, 0L));
            result.add(p);
        }
        return result;
    }

    public PageResult<AnonymousAccessLogSummary> listAnonymousAccessLogs(long page, long size, String ip) {
        return PageResult.of(anonymousAccessLogMapper.selectSummaryPage(new Page<>(page, size),
                StringUtils.hasText(ip) ? ip.trim() : null));
    }

    public PageResult<VisitorAccessLog> listAccessLogs(long page, long size, String keyword, String ip) {
        LambdaQueryWrapper<VisitorAccessLog> query = new LambdaQueryWrapper<VisitorAccessLog>()
                .orderByDesc(VisitorAccessLog::getLogTime);
        if (StringUtils.hasText(keyword)) {
            query.like(VisitorAccessLog::getUsername, keyword.trim());
        }
        if (StringUtils.hasText(ip)) {
            query.like(VisitorAccessLog::getIp, ip.trim());
        }
        return PageResult.of(accessLogMapper.selectPage(new Page<>(page, size), query));
    }
}
