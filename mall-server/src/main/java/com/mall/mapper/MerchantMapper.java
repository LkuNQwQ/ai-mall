package com.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.annotation.AutoFill;
import com.mall.entity.Merchant;
import com.mall.enumeration.OperationType;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商家后台账号持久层接口
 */
@Mapper
public interface MerchantMapper extends BaseMapper<Merchant> {

    @AutoFill(OperationType.INSERT)
    default int insertWithAutoFill(Merchant merchant) {
        return insert(merchant);
    }

    @AutoFill(OperationType.UPDATE)
    default int updateByIdWithAutoFill(Merchant merchant) {
        return updateById(merchant);
    }
}
