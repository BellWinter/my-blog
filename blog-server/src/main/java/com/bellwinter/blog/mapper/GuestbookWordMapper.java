package com.bellwinter.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bellwinter.blog.entity.GuestbookWord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 留言词库 Mapper
 */
@Mapper
public interface GuestbookWordMapper extends BaseMapper<GuestbookWord> {
}
