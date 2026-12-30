package com.mall.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 商家工作台核心运营数据视图
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "工作台运营数据 VO")
public class BusinessDataVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "营业额（元）")
    private Double turnover;

    @Schema(description = "有效完成订单数")
    private Integer validOrderCount;

    @Schema(description = "订单完成率（0~1）")
    private Double orderCompletionRate;

    @Schema(description = "平均客单价（元）")
    private Double unitPrice;

    @Schema(description = "新增注册会员数")
    private Integer newUsers;
}
