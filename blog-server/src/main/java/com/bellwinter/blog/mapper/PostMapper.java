package com.bellwinter.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bellwinter.blog.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 文章 Mapper
 * - BaseMapper 提供单表 CRUD
 * - 自定义方法对应 blog.xml 中的联表查询
 */
@Mapper
public interface PostMapper extends BaseMapper<Post> {

    /**
     * 分页查询已发布文章（LEFT JOIN 分类/作者，含过滤条件）
     * 排序：is_featured DESC, published_at DESC
     */
    List<Map<String, Object>> selectPublishedPosts(
            @Param("categoryId") Integer categoryId,
            @Param("tagSlug") String tagSlug,
            @Param("limit") int limit,
            @Param("offset") int offset);

    /** 已发布文章总数（含过滤条件） */
    long countPublishedPosts(@Param("categoryId") Integer categoryId, @Param("tagSlug") String tagSlug);

    /** 按 slug 查询文章详情（LEFT JOIN 分类/作者） */
    Map<String, Object> selectPostBySlug(@Param("slug") String slug);

    /** 浏览量 +1 */
    int incrementViews(@Param("id") Integer id);

    /**
     * 搜索已发布文章（title/excerpt/content LIKE）
     */
    List<Map<String, Object>> searchPosts(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    /** 搜索结果总数 */
    long countSearchResults(@Param("keyword") String keyword);

    @org.apache.ibatis.annotations.Select("SELECT COALESCE(SUM(views), 0) FROM posts")
    long sumViews();

    /** 已发布文章总数（主页统计条用） */
    @org.apache.ibatis.annotations.Select("SELECT COUNT(*) FROM posts WHERE status = 'published'")
    long countPublished();

    @org.apache.ibatis.annotations.Select("SELECT tag_id FROM post_tags WHERE post_id = #{postId}")
    List<Integer> selectTagIds(@Param("postId") Integer postId);

    @org.apache.ibatis.annotations.Delete("DELETE FROM post_tags WHERE post_id = #{postId}")
    int deleteTags(@Param("postId") Integer postId);

    @org.apache.ibatis.annotations.Insert("INSERT INTO post_tags (post_id, tag_id) VALUES (#{postId}, #{tagId})")
    int insertTag(@Param("postId") Integer postId, @Param("tagId") Integer tagId);
}
