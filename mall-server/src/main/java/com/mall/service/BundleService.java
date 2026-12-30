package com.mall.service;

import com.mall.dto.BundleDTO;
import com.mall.dto.BundlePageQueryDTO;
import com.mall.entity.Bundle;
import com.mall.result.PageResult;
import com.mall.vo.BundleProductItemVO;
import com.mall.vo.BundleVO;

import java.util.List;

/**
 * 电商组合套装管理服务接口
 */
public interface BundleService {

    void saveWithProducts(BundleDTO bundleDTO);

    PageResult<BundleVO> pageQuery(BundlePageQueryDTO queryDTO);

    BundleVO getByIdWithProducts(Long id);

    void updateWithProducts(BundleDTO bundleDTO);

    void deleteBatch(List<Long> ids);

    void updateStatus(Integer status, Long id);

    List<Bundle> listOnSaleByCategoryId(Long categoryId);

    List<Bundle> listHotOnSaleBundles(int limit);

    List<BundleProductItemVO> getProductItems(Long bundleId);
}
