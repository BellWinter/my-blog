package com.bellwinter.blog.module.blog.service;

import com.bellwinter.blog.module.blog.vo.PageVO;

import java.util.List;
import java.util.Map;

/**
 * 博客公开内容服务
 */
public interface BlogService {

    /**
     * 文章分页列表（Redis 缓存 5min）
     * 支持 categoryId / tagSlug 过滤
     */
    PageVO<Map<String, Object>> listPosts(Integer page, Integer size, Integer categoryId, String tagSlug);

    /**
     * 文章详情（按 slug，浏览量 +1 走 Redis 计数）
     */
    Map<String, Object> getPostBySlug(String slug);

    /**
     * 文章标签列表（按 slug）
     */
    List<Map<String, Object>> getPostTags(String slug);

    /**
     * 分类列表（含文章数）
     */
    List<Map<String, Object>> listCategories();

    /**
     * 标签列表（含文章数）
     */
    List<Map<String, Object>> listTags();

    /**
     * 全文搜索（title/excerpt/content LIKE）
     */
    PageVO<Map<String, Object>> searchPosts(String keyword, Integer page, Integer size);

    /**
     * 站点设置（KV 合并为 Map）
     */
    Map<String, String> getSettings();

    /**
     * 站点统计（主页统计条）：文章总量 / 今日访客 / 总访客
     * Redis 缓存 5min，与前端 5 分钟轮询对齐
     */
    Map<String, Object> getStats();
}
