package com.mall.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 商家端各状态订单数量统计视图
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单各状态数量统计 VO")
public class OrderStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "待付款订单数")
    private Integer pendingPayment;

    @Schema(description = "待发货订单数")
    private Integer toBeShipped;

    @Schema(description = "已发货订单数")
    private Integer shipped;
}
