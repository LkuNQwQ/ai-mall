package com.mall.vo;

import com.mall.entity.ProductSpec;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品详情与列表响应视图（聚合所属类目名称及规格列表）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商品信息响应 VO")
public class ProductVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private Long categoryId;
    private String categoryName;
    private String brand;
    private String subtitle;
    private BigDecimal price;
    private Integer stock;
    private Integer sales;
    private String image;
    private String description;
    private Integer status;
    private LocalDateTime updateTime;

    @Schema(description = "商品规格属性列表")
    @Builder.Default
    private List<ProductSpec> specs = new ArrayList<>();
}
