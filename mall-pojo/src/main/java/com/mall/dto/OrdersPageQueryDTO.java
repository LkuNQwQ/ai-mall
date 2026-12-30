package com.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商家端与客户端通用订单分页检索条件
 */
@Data
@Schema(description = "订单分页检索 DTO")
public class OrdersPageQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int page = 1;
    private int pageSize = 10;

    @Schema(description = "订单号模糊匹配")
    private String number;

    @Schema(description = "收货人手机号模糊匹配")
    private String phone;

    @Schema(description = "订单状态：1待付款 2待发货 3已发货 4已完成 5已取消 6售后退款")
    private Integer status;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "下单开始时间")
    private LocalDateTime beginTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "下单结束时间")
    private LocalDateTime endTime;

    @Schema(description = "会员 ID（客户端查自身历史订单时由后端自动注入）")
    private Long userId;
}
