package com.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 客户端会员持久层接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
