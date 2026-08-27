package com.bellwinter.blog.module.star.service;

import com.bellwinter.blog.common.PageResult;

import java.util.List;
import java.util.Map;

/**
 * 星空足迹 · 访客点亮服务
 */
public interface StarService {

    /** 星星列表 + 总数（Redis 缓存 1 小时，星星永久保留） */
    Map<String, Object> listStars();

    /** 当前 IP 点亮一颗星（每个 IP 仅一次），返回新星坐标 + 最新总数 */
    Map<String, Object> lightStar(String ip);

    /** 查询当前 IP 是否已点亮 + 我的星坐标 */
    Map<String, Object> myStar(String ip);

    /** 管理端星星分页（含 IP，供后台管理） */
    PageResult<Map<String, Object>> listStarsAdmin(long page, long size);

    /** 管理端删除一颗星 */
    void deleteStar(Long id);
}
