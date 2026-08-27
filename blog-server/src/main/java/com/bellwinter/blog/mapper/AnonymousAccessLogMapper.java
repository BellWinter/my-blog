package com.bellwinter.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bellwinter.blog.entity.AnonymousAccessLog;
import com.bellwinter.blog.module.auth.vo.AnonymousAccessLogSummary;
import com.bellwinter.blog.module.auth.vo.VisitTrendPoint;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AnonymousAccessLogMapper extends BaseMapper<AnonymousAccessLog> {

    @Select("SELECT ip, COUNT(*) AS visit_count, MIN(visit_time) AS first_visit_time, "
            + "MAX(visit_time) AS last_visit_time, "
            + "SUBSTRING_INDEX(GROUP_CONCAT(browser ORDER BY visit_time DESC), ',', 1) AS browser, "
            + "SUBSTRING_INDEX(GROUP_CONCAT(device ORDER BY visit_time DESC), ',', 1) AS device, "
            + "SUBSTRING_INDEX(GROUP_CONCAT(user_agent ORDER BY visit_time DESC SEPARATOR '||'), '||', 1) AS user_agent "
            + "FROM anonymous_access_logs "
            + "WHERE (#{ip} IS NULL OR #{ip} = '' OR ip LIKE CONCAT('%', #{ip}, '%')) "
            + "GROUP BY ip ORDER BY last_visit_time DESC")
    IPage<AnonymousAccessLogSummary> selectSummaryPage(Page<AnonymousAccessLogSummary> page, @Param("ip") String ip);

    /** 匿名访问日志按天统计（近 N 天，含当天） */
    @Select("SELECT DATE_FORMAT(visit_time, '%Y-%m-%d') AS date, COUNT(*) AS count "
            + "FROM anonymous_access_logs "
            + "WHERE visit_time >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY) "
            + "GROUP BY DATE_FORMAT(visit_time, '%Y-%m-%d') "
            + "ORDER BY date ASC")
    List<VisitTrendPoint> selectDailyTrend(@Param("days") int days);
}
