package com.bellwinter.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bellwinter.blog.entity.GuestbookMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * 时空留言 Mapper
 */
@Mapper
public interface GuestbookMessageMapper extends BaseMapper<GuestbookMessage> {
}
