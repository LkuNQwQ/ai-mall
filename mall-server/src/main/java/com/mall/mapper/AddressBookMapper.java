package com.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.entity.AddressBook;
import org.apache.ibatis.annotations.Mapper;

/**
 * 会员收货地址簿持久层接口
 */
@Mapper
public interface AddressBookMapper extends BaseMapper<AddressBook> {
}
