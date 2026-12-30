package com.mall.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 商家工作台今日订单状态总览视图
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "工作台订单总览 VO")
public class OrderOverViewVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "待发货订单数")
    private Integer toBeShippedOrders;

    @Schema(description = "已发货运输中订单数")
    private Integer shippedOrders;

    @Schema(description = "已完成订单数")
    private Integer completedOrders;

    @Schema(description = "已取消/退款订单数")
    private Integer cancelledOrders;

    @Schema(description = "今日全部订单数")
    private Integer allOrders;
}
