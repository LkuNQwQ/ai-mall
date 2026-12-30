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
 * 电商商品 SPU 实体（对应原苍穹外卖 Dish 菜品模型，扩展品牌、卖点、库存与销量字段）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("product")
@Schema(description = "电商商品 SPU 实体")
public class Product implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "商品 ID")
    private Long id;

    @Schema(description = "商品标题名称")
    private String name;

    @Schema(description = "所属类目 ID")
    private Long categoryId;

    @Schema(description = "所属品牌名称")
    private String brand;

    @Schema(description = "商品副标题 / 核心卖点摘要")
    private String subtitle;

    @Schema(description = "销售价格（元）")
    private BigDecimal price;

    @Schema(description = "可售库存数量（下单通过 Redisson 锁 + SQL 原子扣减）")
    private Integer stock;

    @Schema(description = "累计销量")
    private Integer sales;

    @Schema(description = "商品主图 URL")
    private String image;

    @Schema(description = "商品详细图文描述（同时用于构建 Spring AI RAG 知识文档）")
    private String description;

    @Schema(description = "上架状态：1 上架在售，0 已下架")
    private Integer status;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Long createUser;
    private Long updateUser;
}
