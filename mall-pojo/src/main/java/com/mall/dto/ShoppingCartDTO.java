package com.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 客户端购物车加购 / 减购请求参数
 */
@Data
@Schema(description = "购物车操作 DTO")
public class ShoppingCartDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "单品 ID（与 bundleId 二选一）")
    private Long productId;

    @Schema(description = "组合套装 ID（与 productId 二选一）")
    private Long bundleId;

    @Schema(description = "所选商品规格，如：星光黑/256GB")
    private String productSpec;

    @Schema(description = "本次加购件数（默认 1）", example = "1")
    private Integer quantity = 1;
}
