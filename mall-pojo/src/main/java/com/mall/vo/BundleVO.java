package com.mall.vo;

import com.mall.entity.BundleProduct;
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
 * 组合套装详情响应视图
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "组合套装响应 VO")
public class BundleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long categoryId;
    private String categoryName;
    private String name;
    private BigDecimal price;
    private Integer stock;
    private Integer sales;
    private Integer status;
    private String description;
    private String image;
    private LocalDateTime updateTime;

    @Schema(description = "套装内包含的商品关系列表")
    @Builder.Default
    private List<BundleProduct> bundleProducts = new ArrayList<>();
}
