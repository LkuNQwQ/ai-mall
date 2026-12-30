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
 * 商城购物车明细实体（对应原 ShoppingCart，字段由菜品/口味升级为商品/规格/套装）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("shopping_cart")
@Schema(description = "购物车条目实体")
public class ShoppingCart implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "商品或套装名称快照")
    private String name;

    @Schema(description = "所属会员 ID")
    private Long userId;

    @Schema(description = "商品 ID（单品加购时有值）")
    private Long productId;

    @Schema(description = "组合套装 ID（套装加购时有值）")
    private Long bundleId;

    @Schema(description = "用户所选商品规格，例如：星光黑/256GB")
    private String productSpec;

    @Schema(description = "购买数量")
    private Integer number;

    @Schema(description = "商品单价快照（元）")
    private BigDecimal amount;

    @Schema(description = "商品主图 URL")
    private String image;

    @Schema(description = "加购时间")
    private LocalDateTime createTime;
}
