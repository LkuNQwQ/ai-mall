package com.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.annotation.AutoFill;
import com.mall.entity.Product;
import com.mall.enumeration.OperationType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 商品 SPU 持久层接口（含防超卖乐观扣减库存与取消订单回滚库存原子 SQL）
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    @AutoFill(OperationType.INSERT)
    default int insertWithAutoFill(Product product) {
        return insert(product);
    }

    @AutoFill(OperationType.UPDATE)
    default int updateByIdWithAutoFill(Product product) {
        return updateById(product);
    }

    /**
     * 数据库层原子扣减库存并累加销量（配合 Redisson 分布式锁形成双保险，彻底杜绝超卖）
     *
     * @param id       商品 ID
     * @param quantity 扣减件数
     * @return 受影响行数（返回 1 表示扣减成功，0 表示库存不足或商品已下架）
     */
    @Update("UPDATE product SET stock = stock - #{quantity}, sales = sales + #{quantity}, update_time = NOW() " +
            "WHERE id = #{id} AND status = 1 AND stock >= #{quantity}")
    int deductStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    /**
     * 取消订单或退款时原子回滚商品库存与销量
     */
    @Update("UPDATE product SET stock = stock + #{quantity}, sales = GREATEST(sales - #{quantity}, 0), update_time = NOW() " +
            "WHERE id = #{id}")
    int restoreStock(@Param("id") Long id, @Param("quantity") Integer quantity);
}
