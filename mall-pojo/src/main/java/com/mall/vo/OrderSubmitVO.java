package com.mall.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户提交订单成功响应视图
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "下单结果 VO")
public class OrderSubmitVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单主键 ID")
    private Long id;

    @Schema(description = "唯一业务订单号")
    private String orderNumber;

    @Schema(description = "实付总金额（含运费）")
    private BigDecimal orderAmount;

    @Schema(description = "运费金额")
    private BigDecimal freightAmount;

    @Schema(description = "下单时间")
    private LocalDateTime orderTime;
}
