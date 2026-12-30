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

/**
 * 商品可选规格属性实体（对应原苍穹外卖 DishFlavor 口味模型，改造为颜色/容量/版本等电商规格）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("product_spec")
@Schema(description = "商品规格属性实体")
public class ProductSpec implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "规格 ID")
    private Long id;

    @Schema(description = "关联商品 ID")
    private Long productId;

    @Schema(description = "规格名称，例如：颜色、内存容量、尺码")
    private String name;

    @Schema(description = "规格可选值 JSON 数组字符串，例如：[\"星光黑\",\"钛空银\"]")
    private String value;
}
