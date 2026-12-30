package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.mall.context.BaseContext;
import com.mall.entity.AddressBook;
import com.mall.mapper.AddressBookMapper;
import com.mall.service.AddressBookService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 会员收货地址簿服务实现（完整复用原 AddressBookServiceImpl 业务规则）
 */
@Service
@RequiredArgsConstructor
public class AddressBookServiceImpl implements AddressBookService {

    private final AddressBookMapper addressBookMapper;

    @Override
    public List<AddressBook> list(AddressBook condition) {
        return addressBookMapper.selectList(new LambdaQueryWrapper<AddressBook>()
                .eq(condition.getUserId() != null, AddressBook::getUserId, condition.getUserId())
                .eq(condition.getIsDefault() != null, AddressBook::getIsDefault, condition.getIsDefault())
                .orderByDesc(AddressBook::getIsDefault)
                .orderByDesc(AddressBook::getId));
    }

    @Override
    public void save(AddressBook addressBook) {
        addressBook.setUserId(BaseContext.getCurrentId());
        if (addressBook.getIsDefault() == null) {
            addressBook.setIsDefault(0);
        }
        addressBookMapper.insert(addressBook);
    }

    @Override
    public AddressBook getById(Long id) {
        return addressBookMapper.selectById(id);
    }

    @Override
    public void update(AddressBook addressBook) {
        addressBookMapper.updateById(addressBook);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(AddressBook addressBook) {
        Long userId = BaseContext.getCurrentId();
        // 1. 先将该会员的所有地址取消默认标记
        addressBookMapper.update(null, new LambdaUpdateWrapper<AddressBook>()
                .eq(AddressBook::getUserId, userId)
                .set(AddressBook::getIsDefault, 0));
        // 2. 将目标地址设为默认收货地址
        addressBook.setUserId(userId);
        addressBook.setIsDefault(1);
        addressBookMapper.updateById(addressBook);
    }

    @Override
    public void deleteById(Long id) {
        addressBookMapper.deleteById(id);
    }

    @Override
    public AddressBook getDefault(Long userId) {
        return addressBookMapper.selectOne(new LambdaQueryWrapper<AddressBook>()
                .eq(AddressBook::getUserId, userId)
                .eq(AddressBook::getIsDefault, 1)
                .last("LIMIT 1"));
    }
}
