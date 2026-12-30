package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.constant.MessageConstant;
import com.mall.constant.StatusConstant;
import com.mall.dto.CategoryDTO;
import com.mall.dto.CategoryPageQueryDTO;
import com.mall.entity.Bundle;
import com.mall.entity.Category;
import com.mall.entity.Product;
import com.mall.exception.BaseException;
import com.mall.mapper.BundleMapper;
import com.mall.mapper.CategoryMapper;
import com.mall.mapper.ProductMapper;
import com.mall.result.PageResult;
import com.mall.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 商城商品类目服务实现（完整保留删除前关联校验逻辑，保护商品与套装数据完整性）
 */
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final ProductMapper productMapper;
    private final BundleMapper bundleMapper;

    @Override
    public void save(CategoryDTO categoryDTO) {
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);
        category.setStatus(StatusConstant.ENABLE);
        categoryMapper.insertWithAutoFill(category);
    }

    @Override
    public PageResult<Category> pageQuery(CategoryPageQueryDTO queryDTO) {
        Page<Category> page = new Page<>(queryDTO.getPage(), queryDTO.getPageSize());
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<Category>()
                .like(StringUtils.hasText(queryDTO.getName()), Category::getName, queryDTO.getName())
                .eq(queryDTO.getType() != null, Category::getType, queryDTO.getType())
                .orderByAsc(Category::getSort)
                .orderByDesc(Category::getCreateTime);
        Page<Category> result = categoryMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    @Override
    public void deleteById(Long id) {
        Long productCount = productMapper.selectCount(
                new LambdaQueryWrapper<Product>().eq(Product::getCategoryId, id));
        if (productCount != null && productCount > 0) {
            throw new BaseException(MessageConstant.CATEGORY_BE_RELATED_BY_PRODUCT);
        }
        Long bundleCount = bundleMapper.selectCount(
                new LambdaQueryWrapper<Bundle>().eq(Bundle::getCategoryId, id));
        if (bundleCount != null && bundleCount > 0) {
            throw new BaseException(MessageConstant.CATEGORY_BE_RELATED_BY_BUNDLE);
        }
        categoryMapper.deleteById(id);
    }

    @Override
    public void update(CategoryDTO categoryDTO) {
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);
        categoryMapper.updateByIdWithAutoFill(category);
    }

    @Override
    public void updateStatus(Integer status, Long id) {
        categoryMapper.updateByIdWithAutoFill(Category.builder().id(id).status(status).build());
    }

    @Override
    public List<Category> list(Integer type) {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, StatusConstant.ENABLE)
                .eq(type != null, Category::getType, type)
                .orderByAsc(Category::getSort)
                .orderByDesc(Category::getCreateTime));
    }
}
