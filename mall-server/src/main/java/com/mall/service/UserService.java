package com.mall.service;

import com.mall.dto.UserLoginDTO;
import com.mall.entity.User;

/**
 * 客户端会员登录与账户服务接口
 */
public interface UserService {

    User login(UserLoginDTO loginDTO);

    User getById(Long id);
}
