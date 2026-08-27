package com.bellwinter.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bellwinter.blog.entity.Star;
import org.apache.ibatis.annotations.Mapper;

/**
 * 访客星星 Mapper
 */
@Mapper
public interface StarMapper extends BaseMapper<Star> {
}
