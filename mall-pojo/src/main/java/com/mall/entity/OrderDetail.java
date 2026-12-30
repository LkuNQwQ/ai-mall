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

/**
 * 电商订单商品明细实体（用于订单详情展示及取消订单时的库存回滚依据）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("order_detail")
@Schema(description = "订单明细实体")
public class OrderDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "商品或套装名称快照")
    private String name;

    @Schema(description = "关联主订单 ID")
    private Long orderId;

    @Schema(description = "商品 ID")
    private Long productId;

    @Schema(description = "组合套装 ID")
    private Long bundleId;

    @Schema(description = "所选商品规格快照")
    private String productSpec;

    @Schema(description = "购买数量")
    private Integer number;

    @Schema(description = "成交单价快照（元）")
    private BigDecimal amount;

    @Schema(description = "商品主图 URL")
    private String image;
}
