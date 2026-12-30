package com.mall.vo;

import com.mall.entity.OrderDetail;
import com.mall.entity.Orders;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 订单详情完整响应视图（在 Orders 基础上聚合商品摘要与订单明细列表）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单详情响应 VO")
public class OrderVO extends Orders {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单商品概要拼接文本，例如：AirPods Pro*1; 氮化镓充电头*2;")
    private String orderProducts;

    @Schema(description = "订单商品明细清单")
    private List<OrderDetail> orderDetailList;
}
