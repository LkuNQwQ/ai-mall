package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.constant.MessageConstant;
import com.mall.constant.StatusConstant;
import com.mall.context.BaseContext;
import com.mall.dto.ShoppingCartDTO;
import com.mall.entity.Bundle;
import com.mall.entity.Product;
import com.mall.entity.ShoppingCart;
import com.mall.exception.BaseException;
import com.mall.mapper.BundleMapper;
import com.mall.mapper.ProductMapper;
import com.mall.mapper.ShoppingCartMapper;
import com.mall.service.ShoppingCartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 商城购物车服务实现
 * <p>复用原 ShoppingCartServiceImpl 合并同款逻辑，增加商品/套装上架与库存前置校验，同时可供 Spring AI 导购 Tool 调用自动加购。</p>
 */
@Service
@RequiredArgsConstructor
public class ShoppingCartServiceImpl implements ShoppingCartService {

    private final ShoppingCartMapper shoppingCartMapper;
    private final ProductMapper productMapper;
    private final BundleMapper bundleMapper;

    @Override
    public void add(ShoppingCartDTO cartDTO) {
        Long userId = BaseContext.getCurrentId();
        int addQty = (cartDTO.getQuantity() == null || cartDTO.getQuantity() <= 0) ? 1 : cartDTO.getQuantity();

        ShoppingCart existing = findExistingCartItem(userId, cartDTO);
        if (existing != null) {
            int newNum = existing.getNumber() + addQty;
            validateStockEnough(cartDTO.getProductId(), cartDTO.getBundleId(), newNum);
            existing.setNumber(newNum);
            shoppingCartMapper.updateById(existing);
            return;
        }

        validateStockEnough(cartDTO.getProductId(), cartDTO.getBundleId(), addQty);
        ShoppingCart cart = ShoppingCart.builder()
                .userId(userId)
                .productId(cartDTO.getProductId())
                .bundleId(cartDTO.getBundleId())
                .productSpec(cartDTO.getProductSpec())
                .number(addQty)
                .createTime(LocalDateTime.now())
                .build();

        if (cartDTO.getProductId() != null) {
            Product product = productMapper.selectById(cartDTO.getProductId());
            if (product == null || !StatusConstant.ENABLE.equals(product.getStatus())) {
                throw new BaseException("商品不存在或已下架");
            }
            cart.setName(product.getName());
            cart.setImage(product.getImage());
            cart.setAmount(product.getPrice());
        } else if (cartDTO.getBundleId() != null) {
            Bundle bundle = bundleMapper.selectById(cartDTO.getBundleId());
            if (bundle == null || !StatusConstant.ENABLE.equals(bundle.getStatus())) {
                throw new BaseException("组合套装不存在或已下架");
            }
            cart.setName(bundle.getName());
            cart.setImage(bundle.getImage());
            cart.setAmount(bundle.getPrice());
        } else {
            throw new BaseException("请指定要加入购物车的商品或套装 ID");
        }

        shoppingCartMapper.insert(cart);
    }

    @Override
    public void sub(ShoppingCartDTO cartDTO) {
        Long userId = BaseContext.getCurrentId();
        ShoppingCart existing = findExistingCartItem(userId, cartDTO);
        if (existing == null) {
            return;
        }
        if (existing.getNumber() <= 1) {
            shoppingCartMapper.deleteById(existing.getId());
        } else {
            existing.setNumber(existing.getNumber() - 1);
            shoppingCartMapper.updateById(existing);
        }
    }

    @Override
    public List<ShoppingCart> listCurrentUserCart() {
        Long userId = BaseContext.getCurrentId();
        return shoppingCartMapper.selectList(new LambdaQueryWrapper<ShoppingCart>()
                .eq(ShoppingCart::getUserId, userId)
                .orderByDesc(ShoppingCart::getCreateTime));
    }

    @Override
    public void cleanCurrentUserCart() {
        Long userId = BaseContext.getCurrentId();
        shoppingCartMapper.delete(new LambdaQueryWrapper<ShoppingCart>().eq(ShoppingCart::getUserId, userId));
    }

    private ShoppingCart findExistingCartItem(Long userId, ShoppingCartDTO dto) {
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<ShoppingCart>()
                .eq(ShoppingCart::getUserId, userId)
                .eq(dto.getProductId() != null, ShoppingCart::getProductId, dto.getProductId())
                .eq(dto.getBundleId() != null, ShoppingCart::getBundleId, dto.getBundleId());
        if (StringUtils.hasText(dto.getProductSpec())) {
            wrapper.eq(ShoppingCart::getProductSpec, dto.getProductSpec());
        } else {
            wrapper.and(w -> w.isNull(ShoppingCart::getProductSpec).or().eq(ShoppingCart::getProductSpec, ""));
        }
        return shoppingCartMapper.selectOne(wrapper.last("LIMIT 1"));
    }

    private void validateStockEnough(Long productId, Long bundleId, int requiredQty) {
        if (productId != null) {
            Product product = productMapper.selectById(productId);
            if (product == null || product.getStock() == null || product.getStock() < requiredQty) {
                throw new BaseException(MessageConstant.STOCK_NOT_ENOUGH);
            }
        } else if (bundleId != null) {
            Bundle bundle = bundleMapper.selectById(bundleId);
            if (bundle == null || bundle.getStock() == null || bundle.getStock() < requiredQty) {
                throw new BaseException(MessageConstant.STOCK_NOT_ENOUGH);
            }
        }
    }
}
