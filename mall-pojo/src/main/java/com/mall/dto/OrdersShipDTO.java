package com.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商家端订单发货请求参数（填写物流单号）
 */
@Data
@Schema(description = "商家发货 DTO")
public class OrdersShipDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单 ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "快递公司名称", example = "顺丰速运")
    private String shippingCompany;

    @Schema(description = "物流运单号", example = "SF168899002211")
    private String shippingNo;
}
