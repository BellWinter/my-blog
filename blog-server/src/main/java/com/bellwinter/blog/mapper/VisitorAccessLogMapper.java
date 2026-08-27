package com.bellwinter.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bellwinter.blog.entity.VisitorAccessLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface VisitorAccessLogMapper extends BaseMapper<VisitorAccessLog> {

    /** 今日独立访客数（登录日志 + 匿名日志两张表按 IP 去重，主页统计条用） */
    @org.apache.ibatis.annotations.Select({
            "SELECT COUNT(*) FROM (",
            "  SELECT ip COLLATE utf8mb4_unicode_ci AS ip FROM visitor_access_logs WHERE DATE(log_time) = CURDATE()",
            "  UNION",
            "  SELECT ip COLLATE utf8mb4_unicode_ci AS ip FROM anonymous_access_logs WHERE DATE(visit_time) = CURDATE()",
            ") t"
    })
    long countTodayVisitors();
}
