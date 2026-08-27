package com.bellwinter.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bellwinter.blog.entity.Setting;
import org.apache.ibatis.annotations.Mapper;

/**
 * 站点设置 Mapper（KV 结构）
 */
@Mapper
public interface SettingMapper extends BaseMapper<Setting> {
}
