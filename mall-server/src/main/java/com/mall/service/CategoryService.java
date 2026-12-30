package com.mall.service;

import com.mall.dto.CategoryDTO;
import com.mall.dto.CategoryPageQueryDTO;
import com.mall.entity.Category;
import com.mall.result.PageResult;

import java.util.List;

/**
 * 商品类目管理服务接口
 */
public interface CategoryService {

    void save(CategoryDTO categoryDTO);

    PageResult<Category> pageQuery(CategoryPageQueryDTO queryDTO);

    void deleteById(Long id);

    void update(CategoryDTO categoryDTO);

    void updateStatus(Integer status, Long id);

    List<Category> list(Integer type);
}
