package com.mall.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 商家工作台商品与套装上下架总览视图
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商品/套装上下架总览 VO")
public class ProductOverViewVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "在售数量")
    private Integer onSale;

    @Schema(description = "下架数量")
    private Integer offShelf;
}
