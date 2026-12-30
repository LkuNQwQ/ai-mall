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
 * 组合套装与商品多对多关联实体（对应原苍穹外卖 SetmealDish）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("bundle_product")
@Schema(description = "组合套装内含商品明细实体")
public class BundleProduct implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "套装 ID")
    private Long bundleId;

    @Schema(description = "商品 ID")
    private Long productId;

    @Schema(description = "商品名称快照")
    private String name;

    @Schema(description = "商品原价快照")
    private BigDecimal price;

    @Schema(description = "套装内包含该商品件数")
    private Integer copies;
}
