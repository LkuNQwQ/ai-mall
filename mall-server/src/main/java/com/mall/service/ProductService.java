package com.mall.service;

import com.mall.dto.ProductDTO;
import com.mall.dto.ProductPageQueryDTO;
import com.mall.entity.Product;
import com.mall.result.PageResult;
import com.mall.vo.ProductVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 电商商品 SPU 与规格管理服务接口
 */
public interface ProductService {

    void saveWithSpecs(ProductDTO productDTO);

    PageResult<ProductVO> pageQuery(ProductPageQueryDTO queryDTO);

    ProductVO getByIdWithSpecs(Long id);

    void updateWithSpecs(ProductDTO productDTO);

    void deleteBatch(List<Long> ids);

    void updateStatus(Integer status, Long id);

    void updateStock(Long id, Integer stock);

    List<Product> listByCategoryId(Long categoryId);

    /**
     * 客户端查询指定类目下的在售商品及规格列表（带 Redis 缓存）
     */
    List<ProductVO> listOnSaleWithSpecs(Long categoryId);

    /**
     * 按关键词与价格上限检索在售商品（供客户端搜索页与 Spring AI Tool Calling 共用）
     */
    List<ProductVO> searchOnSaleProducts(String keyword, BigDecimal maxPrice);
}
