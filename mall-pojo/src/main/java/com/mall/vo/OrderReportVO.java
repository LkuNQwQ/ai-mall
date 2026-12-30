package com.mall.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 订单量与完成率统计响应视图
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单统计 VO")
public class OrderReportVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String dateList;
    private String orderCountList;
    private String validOrderCountList;
    private Integer totalOrderCount;
    private Integer validOrderCount;
    private Double orderCompletionRate;
}
