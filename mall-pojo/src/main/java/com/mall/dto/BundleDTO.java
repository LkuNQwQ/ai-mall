package com.mall.dto;

import com.mall.entity.BundleProduct;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 商家端新增/修改组合套装请求参数
 */
@Data
@Schema(description = "组合套装新增/修改 DTO")
public class BundleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @Schema(description = "所属套装类目 ID")
    private Long categoryId;

    @Schema(description = "组合套装名称")
    private String name;

    @Schema(description = "套装优惠价（元）")
    private BigDecimal price;

    @Schema(description = "套装库存数量")
    private Integer stock;

    @Schema(description = "状态：1 上架，0 下架")
    private Integer status;

    @Schema(description = "套装详情说明")
    private String description;

    @Schema(description = "套装主图 URL")
    private String image;

    @Schema(description = "套装包含的商品关联清单")
    private List<BundleProduct> bundleProducts = new ArrayList<>();
}
