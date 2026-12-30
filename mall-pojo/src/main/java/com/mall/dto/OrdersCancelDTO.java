package com.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 取消订单 / 售后退款请求参数
 */
@Data
@Schema(description = "取消订单或退款 DTO")
public class OrdersCancelDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单 ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "取消或退款原因")
    private String cancelReason;
}
