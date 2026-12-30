package com.mall.dto;

import com.mall.entity.ProductSpec;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 商家端新增/修改商品请求参数（含规格列表）
 */
@Data
@Schema(description = "商品新增/修改 DTO")
public class ProductDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品 ID（修改时必传）")
    private Long id;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "所属类目 ID")
    private Long categoryId;

    @Schema(description = "品牌名称")
    private String brand;

    @Schema(description = "卖点副标题")
    private String subtitle;

    @Schema(description = "销售单价（元）")
    private BigDecimal price;

    @Schema(description = "可售库存数量")
    private Integer stock;

    @Schema(description = "商品主图 URL")
    private String image;

    @Schema(description = "商品详细说明")
    private String description;

    @Schema(description = "上架状态：1 上架，0 下架")
    private Integer status;

    @Schema(description = "商品可选规格属性列表")
    private List<ProductSpec> specs = new ArrayList<>();
}
