package com.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.entity.OrderDetail;
import org.apache.ibatis.annotations.Mapper;

/**
 * 电商订单明细持久层接口
 */
@Mapper
public interface OrderDetailMapper extends BaseMapper<OrderDetail> {
}
