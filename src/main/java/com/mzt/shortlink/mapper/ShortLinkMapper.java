package com.mzt.shortlink.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mzt.shortlink.entity.ShortLink;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ShortLinkMapper extends BaseMapper<ShortLink> {
}
