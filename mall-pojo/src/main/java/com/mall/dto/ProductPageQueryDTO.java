package com.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品分页查询条件
 */
@Data
@Schema(description = "商品分页查询 DTO")
public class ProductPageQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int page = 1;
    private int pageSize = 10;

    @Schema(description = "商品名称或品牌关键词")
    private String name;

    @Schema(description = "类目 ID")
    private Long categoryId;

    @Schema(description = "状态：1 上架，0 下架")
    private Integer status;
}
