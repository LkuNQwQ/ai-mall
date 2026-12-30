package com.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.annotation.AutoFill;
import com.mall.entity.Bundle;
import com.mall.enumeration.OperationType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 组合套装持久层接口（含套装库存原子扣减与回滚 SQL）
 */
@Mapper
public interface BundleMapper extends BaseMapper<Bundle> {

    @AutoFill(OperationType.INSERT)
    default int insertWithAutoFill(Bundle bundle) {
        return insert(bundle);
    }

    @AutoFill(OperationType.UPDATE)
    default int updateByIdWithAutoFill(Bundle bundle) {
        return updateById(bundle);
    }

    /**
     * 原子扣减套装库存并累加销量
     */
    @Update("UPDATE bundle SET stock = stock - #{quantity}, sales = sales + #{quantity}, update_time = NOW() " +
            "WHERE id = #{id} AND status = 1 AND stock >= #{quantity}")
    int deductStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    /**
     * 取消订单或退款时回滚套装库存与销量
     */
    @Update("UPDATE bundle SET stock = stock + #{quantity}, sales = GREATEST(sales - #{quantity}, 0), update_time = NOW() " +
            "WHERE id = #{id}")
    int restoreStock(@Param("id") Long id, @Param("quantity") Integer quantity);
}
