package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.constant.MessageConstant;
import com.mall.constant.StatusConstant;
import com.mall.dto.ProductDTO;
import com.mall.dto.ProductPageQueryDTO;
import com.mall.entity.Bundle;
import com.mall.entity.BundleProduct;
import com.mall.entity.Category;
import com.mall.entity.Product;
import com.mall.entity.ProductSpec;
import com.mall.exception.BaseException;
import com.mall.mapper.BundleMapper;
import com.mall.mapper.BundleProductMapper;
import com.mall.mapper.CategoryMapper;
import com.mall.mapper.ProductMapper;
import com.mall.mapper.ProductSpecMapper;
import com.mall.result.PageResult;
import com.mall.service.ProductService;
import com.mall.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 电商商品 SPU 与规格服务实现
 * <p>复用原 DishServiceImpl 的多表事务与联动下架套装逻辑，并升级为电商商品库存、销量、多维度搜索及 Redis 缓存自动失效机制。</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final ProductSpecMapper productSpecMapper;
    private final CategoryMapper categoryMapper;
    private final BundleProductMapper bundleProductMapper;
    private final BundleMapper bundleMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveWithSpecs(ProductDTO productDTO) {
        Product product = new Product();
        BeanUtils.copyProperties(productDTO, product);
        if (product.getStatus() == null) {
            product.setStatus(StatusConstant.ENABLE);
        }
        if (product.getStock() == null) {
            product.setStock(0);
        }
        product.setSales(0);
        productMapper.insertWithAutoFill(product);

        saveSpecs(product.getId(), productDTO.getSpecs());
        evictCategoryCache(product.getCategoryId());
    }

    @Override
    public PageResult<ProductVO> pageQuery(ProductPageQueryDTO queryDTO) {
        Page<Product> page = new Page<>(queryDTO.getPage(), queryDTO.getPageSize());
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .and(StringUtils.hasText(queryDTO.getName()), w -> w
                        .like(Product::getName, queryDTO.getName())
                        .or().like(Product::getBrand, queryDTO.getName()))
                .eq(queryDTO.getCategoryId() != null, Product::getCategoryId, queryDTO.getCategoryId())
                .eq(queryDTO.getStatus() != null, Product::getStatus, queryDTO.getStatus())
                .orderByDesc(Product::getUpdateTime);

        Page<Product> result = productMapper.selectPage(page, wrapper);
        List<ProductVO> voList = assembleProductVOs(result.getRecords(), false);
        return new PageResult<>(result.getTotal(), voList);
    }

    @Override
    public ProductVO getByIdWithSpecs(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            return null;
        }
        return assembleProductVOs(List.of(product), true).get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateWithSpecs(ProductDTO productDTO) {
        Product product = new Product();
        BeanUtils.copyProperties(productDTO, product);
        productMapper.updateByIdWithAutoFill(product);

        // 先删除旧规格再写入新规格，事务保障删旧插新原子一致
        productSpecMapper.delete(new LambdaQueryWrapper<ProductSpec>()
                .eq(ProductSpec::getProductId, productDTO.getId()));
        saveSpecs(productDTO.getId(), productDTO.getSpecs());

        evictAllProductCaches();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return;
        }
        // 1. 校验是否存在上架中的商品
        Long onSaleCount = productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .in(Product::getId, ids)
                .eq(Product::getStatus, StatusConstant.ENABLE));
        if (onSaleCount != null && onSaleCount > 0) {
            throw new BaseException(MessageConstant.PRODUCT_ON_SALE);
        }
        // 2. 校验是否被组合套装引用
        Long refCount = bundleProductMapper.selectCount(new LambdaQueryWrapper<BundleProduct>()
                .in(BundleProduct::getProductId, ids));
        if (refCount != null && refCount > 0) {
            throw new BaseException(MessageConstant.PRODUCT_BE_RELATED_BY_BUNDLE);
        }
        // 3. 删除商品主记录及关联规格
        productMapper.deleteByIds(ids);
        productSpecMapper.delete(new LambdaQueryWrapper<ProductSpec>().in(ProductSpec::getProductId, ids));
        evictAllProductCaches();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Integer status, Long id) {
        productMapper.updateByIdWithAutoFill(Product.builder().id(id).status(status).build());

        // 若商品下架，联动下架所有包含该商品的组合套装（复用原苍穹外卖核心联动规则）
        if (StatusConstant.DISABLE.equals(status)) {
            List<BundleProduct> relations = bundleProductMapper.selectList(
                    new LambdaQueryWrapper<BundleProduct>().eq(BundleProduct::getProductId, id));
            for (BundleProduct rel : relations) {
                bundleMapper.updateByIdWithAutoFill(
                        Bundle.builder().id(rel.getBundleId()).status(StatusConstant.DISABLE).build());
            }
        }
        evictAllProductCaches();
    }

    @Override
    public void updateStock(Long id, Integer stock) {
        if (stock == null || stock < 0) {
            throw new BaseException("库存数量不能小于 0");
        }
        productMapper.updateByIdWithAutoFill(Product.builder().id(id).stock(stock).build());
        evictAllProductCaches();
    }

    @Override
    public List<Product> listByCategoryId(Long categoryId) {
        return productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(categoryId != null, Product::getCategoryId, categoryId)
                .eq(Product::getStatus, StatusConstant.ENABLE)
                .orderByDesc(Product::getSales));
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<ProductVO> listOnSaleWithSpecs(Long categoryId) {
        String cacheKey = StatusConstant.REDIS_PRODUCT_CATEGORY_PREFIX + categoryId;
        try {
            Object cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached instanceof List<?> list) {
                return (List<ProductVO>) list;
            }
        } catch (Exception e) {
            log.warn("读取 Redis 商品类目缓存失败，降级直查数据库：{}", e.getMessage());
        }

        List<Product> products = listByCategoryId(categoryId);
        List<ProductVO> voList = assembleProductVOs(products, true);

        try {
            // 设置 30 分钟随机化 TTL，降低缓存雪崩风险
            redisTemplate.opsForValue().set(cacheKey, voList, 30, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("写入 Redis 商品类目缓存失败：{}", e.getMessage());
        }
        return voList;
    }

    @Override
    public List<ProductVO> searchOnSaleProducts(String keyword, BigDecimal maxPrice) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, StatusConstant.ENABLE)
                .le(maxPrice != null, Product::getPrice, maxPrice)
                .and(StringUtils.hasText(keyword), w -> w
                        .like(Product::getName, keyword)
                        .or().like(Product::getBrand, keyword)
                        .or().like(Product::getSubtitle, keyword)
                        .or().like(Product::getDescription, keyword))
                .orderByDesc(Product::getSales)
                .last("LIMIT 10");

        List<Product> products = productMapper.selectList(wrapper);
        return assembleProductVOs(products, true);
    }

    private void saveSpecs(Long productId, List<ProductSpec> specs) {
        if (CollectionUtils.isEmpty(specs)) {
            return;
        }
        for (ProductSpec spec : specs) {
            spec.setId(null);
            spec.setProductId(productId);
            productSpecMapper.insert(spec);
        }
    }

    private List<ProductVO> assembleProductVOs(List<Product> products, boolean includeSpecs) {
        if (CollectionUtils.isEmpty(products)) {
            return Collections.emptyList();
        }
        Set<Long> categoryIds = products.stream().map(Product::getCategoryId).collect(Collectors.toSet());
        Map<Long, String> categoryNameMap = categoryMapper.selectByIds(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName, (a, b) -> a));

        Map<Long, List<ProductSpec>> specMap = Collections.emptyMap();
        if (includeSpecs) {
            List<Long> productIds = products.stream().map(Product::getId).toList();
            specMap = productSpecMapper.selectList(
                            new LambdaQueryWrapper<ProductSpec>().in(ProductSpec::getProductId, productIds))
                    .stream().collect(Collectors.groupingBy(ProductSpec::getProductId));
        }

        List<ProductVO> result = new ArrayList<>(products.size());
        for (Product product : products) {
            ProductVO vo = new ProductVO();
            BeanUtils.copyProperties(product, vo);
            vo.setCategoryName(categoryNameMap.get(product.getCategoryId()));
            if (includeSpecs) {
                vo.setSpecs(specMap.getOrDefault(product.getId(), Collections.emptyList()));
            }
            result.add(vo);
        }
        return result;
    }

    private void evictCategoryCache(Long categoryId) {
        try {
            if (categoryId != null) {
                redisTemplate.delete(StatusConstant.REDIS_PRODUCT_CATEGORY_PREFIX + categoryId);
            }
        } catch (Exception e) {
            log.warn("清理商品类目缓存失败：{}", e.getMessage());
        }
    }

    private void evictAllProductCaches() {
        try {
            Set<String> keys = redisTemplate.keys(StatusConstant.REDIS_PRODUCT_CATEGORY_PREFIX + "*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        } catch (Exception e) {
            log.warn("批量清理商品缓存失败：{}", e.getMessage());
        }
    }
}
