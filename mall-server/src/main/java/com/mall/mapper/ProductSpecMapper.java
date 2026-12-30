package com.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.entity.ProductSpec;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品规格属性持久层接口
 */
@Mapper
public interface ProductSpecMapper extends BaseMapper<ProductSpec> {
}
