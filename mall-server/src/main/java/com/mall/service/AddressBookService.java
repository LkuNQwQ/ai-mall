package com.mall.service;

import com.mall.entity.AddressBook;

import java.util.List;

/**
 * 客户端收货地址簿服务接口
 */
public interface AddressBookService {

    List<AddressBook> list(AddressBook condition);

    void save(AddressBook addressBook);

    AddressBook getById(Long id);

    void update(AddressBook addressBook);

    void setDefault(AddressBook addressBook);

    void deleteById(Long id);

    AddressBook getDefault(Long userId);
}
