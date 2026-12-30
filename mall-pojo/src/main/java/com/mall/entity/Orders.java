package com.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 电商订单主表实体（由原外卖订单状态机改造为标准电商履约状态机：待付款→待发货→已发货→已完成/已取消/售后退款）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("orders")
@Schema(description = "电商订单主实体")
public class Orders implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 订单状态：1 待付款 */
    public static final Integer PENDING_PAYMENT = 1;
    /** 订单状态：2 待发货（已支付，等待商家配货发出） */
    public static final Integer TO_BE_SHIPPED = 2;
    /** 订单状态：3 已发货（物流运输中） */
    public static final Integer SHIPPED = 3;
    /** 订单状态：4 已完成（用户确认收货或自动签收） */
    public static final Integer COMPLETED = 4;
    /** 订单状态：5 已取消 */
    public static final Integer CANCELLED = 5;
    /** 订单状态：6 售后退款完成 */
    public static final Integer REFUNDED = 6;

    /** 支付状态：0 未支付 */
    public static final Integer UN_PAID = 0;
    /** 支付状态：1 已支付 */
    public static final Integer PAID = 1;
    /** 支付状态：2 已退款 */
    public static final Integer REFUND = 2;

    @TableId(type = IdType.AUTO)
    @Schema(description = "订单主键 ID")
    private Long id;

    @Schema(description = "唯一业务订单号")
    private String number;

    @Schema(description = "订单状态：1待付款 2待发货 3已发货 4已完成 5已取消 6售后退款")
    private Integer status;

    @Schema(description = "下单会员 ID")
    private Long userId;

    @Schema(description = "收货地址簿 ID")
    private Long addressBookId;

    @Schema(description = "下单时间")
    private LocalDateTime orderTime;

    @Schema(description = "支付时间")
    private LocalDateTime checkoutTime;

    @Schema(description = "支付方式：1 微信支付，2 支付宝，3 余额/模拟支付")
    private Integer payMethod;

    @Schema(description = "支付状态：0 未支付，1 已支付，2 已退款")
    private Integer payStatus;

    @Schema(description = "订单实付总金额（含运费，元）")
    private BigDecimal amount;

    @Schema(description = "运费金额（元，满99元默认包邮）")
    private BigDecimal freightAmount;

    @Schema(description = "买家订单备注")
    private String remark;

    @Schema(description = "买家昵称")
    private String userName;

    @Schema(description = "收货人手机号")
    private String phone;

    @Schema(description = "完整收货地址快照")
    private String address;

    @Schema(description = "收货人姓名")
    private String consignee;

    @Schema(description = "快递公司名称（如顺丰速运、京东物流）")
    private String shippingCompany;

    @Schema(description = "物流运单号")
    private String shippingNo;

    @Schema(description = "商家发货时间")
    private LocalDateTime shipTime;

    @Schema(description = "订单完成/签收时间")
    private LocalDateTime completeTime;

    @Schema(description = "取消或退款原因")
    private String cancelReason;

    @Schema(description = "订单取消时间")
    private LocalDateTime cancelTime;
}
