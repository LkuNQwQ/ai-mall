package com.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.entity.ShoppingCart;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商城购物车持久层接口
 */
@Mapper
public interface ShoppingCartMapper extends BaseMapper<ShoppingCart> {
}
