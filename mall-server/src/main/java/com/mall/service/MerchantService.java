package com.mall.service;

import com.mall.dto.MerchantDTO;
import com.mall.dto.MerchantLoginDTO;
import com.mall.dto.MerchantPageQueryDTO;
import com.mall.dto.PasswordEditDTO;
import com.mall.entity.Merchant;
import com.mall.result.PageResult;

/**
 * 商家后台账号与权限管理服务接口
 */
public interface MerchantService {

    Merchant login(MerchantLoginDTO loginDTO);

    void save(MerchantDTO merchantDTO);

    PageResult<Merchant> pageQuery(MerchantPageQueryDTO queryDTO);

    void updateStatus(Integer status, Long id);

    Merchant getById(Long id);

    void update(MerchantDTO merchantDTO);

    void editPassword(PasswordEditDTO passwordEditDTO);
}
