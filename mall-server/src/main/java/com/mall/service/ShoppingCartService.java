package com.mall.service;

import com.mall.dto.ShoppingCartDTO;
import com.mall.entity.ShoppingCart;

import java.util.List;

/**
 * 客户端购物车服务接口
 */
public interface ShoppingCartService {

    void add(ShoppingCartDTO cartDTO);

    void sub(ShoppingCartDTO cartDTO);

    List<ShoppingCart> listCurrentUserCart();

    void cleanCurrentUserCart();
}
