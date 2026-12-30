package com.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 客户端提交订单请求参数
 */
@Data
@Schema(description = "用户下单 DTO")
public class OrdersSubmitDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "收货地址 ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long addressBookId;

    @Schema(description = "支付方式：1 微信支付，2 支付宝，3 余额模拟支付", example = "1")
    private Integer payMethod = 1;

    @Schema(description = "买家订单备注")
    private String remark;
}
