package com.mall.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单支付结果响应视图
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单支付结果 VO")
public class OrderPaymentVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单号")
    private String orderNumber;

    @Schema(description = "支付状态描述")
    private String payStatusDesc;

    @Schema(description = "支付完成时间")
    private LocalDateTime checkoutTime;
}
