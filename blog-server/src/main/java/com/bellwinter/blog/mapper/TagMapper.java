package com.bellwinter.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bellwinter.blog.entity.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 标签 Mapper
 */
@Mapper
public interface TagMapper extends BaseMapper<Tag> {

    /** 文章标签列表（按 name 排序） */
    List<Map<String, Object>> selectPostTags(@Param("postId") Integer postId);

    /** 全部标签（带已发布文章计数） */
    List<Map<String, Object>> selectAllTags();
}
