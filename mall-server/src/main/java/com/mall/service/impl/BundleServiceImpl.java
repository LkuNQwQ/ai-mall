package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.constant.MessageConstant;
import com.mall.constant.StatusConstant;
import com.mall.dto.BundleDTO;
import com.mall.dto.BundlePageQueryDTO;
import com.mall.entity.Bundle;
import com.mall.entity.BundleProduct;
import com.mall.entity.Category;
import com.mall.entity.Product;
import com.mall.exception.BaseException;
import com.mall.mapper.BundleMapper;
import com.mall.mapper.BundleProductMapper;
import com.mall.mapper.CategoryMapper;
import com.mall.mapper.ProductMapper;
import com.mall.result.PageResult;
import com.mall.service.BundleService;
import com.mall.vo.BundleProductItemVO;
import com.mall.vo.BundleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 组合套装服务实现（复用原 SetmealServiceImpl 事务与上架校验规则，适配电商套装库存模型）
 */
@Service
@RequiredArgsConstructor
public class BundleServiceImpl implements BundleService {

    private final BundleMapper bundleMapper;
    private final BundleProductMapper bundleProductMapper;
    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveWithProducts(BundleDTO bundleDTO) {
        Bundle bundle = new Bundle();
        BeanUtils.copyProperties(bundleDTO, bundle);
        if (bundle.getStatus() == null) {
            bundle.setStatus(StatusConstant.DISABLE);
        }
        if (bundle.getStock() == null) {
            bundle.setStock(0);
        }
        bundle.setSales(0);
        bundleMapper.insertWithAutoFill(bundle);

        saveBundleProducts(bundle.getId(), bundleDTO.getBundleProducts());
    }

    @Override
    public PageResult<BundleVO> pageQuery(BundlePageQueryDTO queryDTO) {
        Page<Bundle> page = new Page<>(queryDTO.getPage(), queryDTO.getPageSize());
        LambdaQueryWrapper<Bundle> wrapper = new LambdaQueryWrapper<Bundle>()
                .like(StringUtils.hasText(queryDTO.getName()), Bundle::getName, queryDTO.getName())
                .eq(queryDTO.getCategoryId() != null, Bundle::getCategoryId, queryDTO.getCategoryId())
                .eq(queryDTO.getStatus() != null, Bundle::getStatus, queryDTO.getStatus())
                .orderByDesc(Bundle::getUpdateTime);

        Page<Bundle> result = bundleMapper.selectPage(page, wrapper);
        List<Bundle> records = result.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return new PageResult<>(result.getTotal(), Collections.emptyList());
        }

        Set<Long> categoryIds = records.stream().map(Bundle::getCategoryId).collect(Collectors.toSet());
        Map<Long, String> categoryMap = categoryMapper.selectByIds(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName, (a, b) -> a));

        List<BundleVO> voList = new ArrayList<>(records.size());
        for (Bundle bundle : records) {
            BundleVO vo = new BundleVO();
            BeanUtils.copyProperties(bundle, vo);
            vo.setCategoryName(categoryMap.get(bundle.getCategoryId()));
            voList.add(vo);
        }
        return new PageResult<>(result.getTotal(), voList);
    }

    @Override
    public BundleVO getByIdWithProducts(Long id) {
        Bundle bundle = bundleMapper.selectById(id);
        if (bundle == null) {
            return null;
        }
        BundleVO vo = new BundleVO();
        BeanUtils.copyProperties(bundle, vo);
        Category category = categoryMapper.selectById(bundle.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }
        List<BundleProduct> items = bundleProductMapper.selectList(
                new LambdaQueryWrapper<BundleProduct>().eq(BundleProduct::getBundleId, id));
        vo.setBundleProducts(items);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateWithProducts(BundleDTO bundleDTO) {
        Bundle bundle = new Bundle();
        BeanUtils.copyProperties(bundleDTO, bundle);
        bundleMapper.updateByIdWithAutoFill(bundle);

        bundleProductMapper.delete(new LambdaQueryWrapper<BundleProduct>()
                .eq(BundleProduct::getBundleId, bundleDTO.getId()));
        saveBundleProducts(bundleDTO.getId(), bundleDTO.getBundleProducts());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return;
        }
        Long onSaleCount = bundleMapper.selectCount(new LambdaQueryWrapper<Bundle>()
                .in(Bundle::getId, ids)
                .eq(Bundle::getStatus, StatusConstant.ENABLE));
        if (onSaleCount != null && onSaleCount > 0) {
            throw new BaseException(MessageConstant.BUNDLE_ON_SALE);
        }
        bundleMapper.deleteByIds(ids);
        bundleProductMapper.delete(new LambdaQueryWrapper<BundleProduct>().in(BundleProduct::getBundleId, ids));
    }

    @Override
    public void updateStatus(Integer status, Long id) {
        // 套装上架前校验：内部所有商品均必须处于上架状态
        if (StatusConstant.ENABLE.equals(status)) {
            List<BundleProduct> relations = bundleProductMapper.selectList(
                    new LambdaQueryWrapper<BundleProduct>().eq(BundleProduct::getBundleId, id));
            if (!CollectionUtils.isEmpty(relations)) {
                List<Long> productIds = relations.stream().map(BundleProduct::getProductId).toList();
                Long offShelfCount = productMapper.selectCount(new LambdaQueryWrapper<Product>()
                        .in(Product::getId, productIds)
                        .eq(Product::getStatus, StatusConstant.DISABLE));
                if (offShelfCount != null && offShelfCount > 0) {
                    throw new BaseException(MessageConstant.BUNDLE_ENABLE_FAILED);
                }
            }
        }
        bundleMapper.updateByIdWithAutoFill(Bundle.builder().id(id).status(status).build());
    }

    @Override
    public List<Bundle> listOnSaleByCategoryId(Long categoryId) {
        return bundleMapper.selectList(new LambdaQueryWrapper<Bundle>()
                .eq(categoryId != null, Bundle::getCategoryId, categoryId)
                .eq(Bundle::getStatus, StatusConstant.ENABLE)
                .orderByDesc(Bundle::getSales));
    }

    @Override
    public List<Bundle> listHotOnSaleBundles(int limit) {
        return bundleMapper.selectList(new LambdaQueryWrapper<Bundle>()
                .eq(Bundle::getStatus, StatusConstant.ENABLE)
                .orderByDesc(Bundle::getSales)
                .last("LIMIT " + Math.max(1, limit)));
    }

    @Override
    public List<BundleProductItemVO> getProductItems(Long bundleId) {
        return bundleProductMapper.getProductItemsByBundleId(bundleId);
    }

    private void saveBundleProducts(Long bundleId, List<BundleProduct> items) {
        if (CollectionUtils.isEmpty(items)) {
            return;
        }
        for (BundleProduct item : items) {
            item.setId(null);
            item.setBundleId(bundleId);
            bundleProductMapper.insert(item);
        }
    }
}
