package com.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 订单支付请求参数
 */
@Data
@Schema(description = "订单支付 DTO")
public class OrdersPaymentDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "业务订单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String orderNumber;

    @Schema(description = "支付方式：1 微信支付，2 支付宝，3 余额模拟支付", example = "1")
    private Integer payMethod = 1;
}
