package com.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.annotation.AutoFill;
import com.mall.entity.Category;
import com.mall.enumeration.OperationType;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品类目持久层接口
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    @AutoFill(OperationType.INSERT)
    default int insertWithAutoFill(Category category) {
        return insert(category);
    }

    @AutoFill(OperationType.UPDATE)
    default int updateByIdWithAutoFill(Category category) {
        return updateById(category);
    }
}
