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
 * 电商组合套装 / 优惠礼包实体（对应原苍穹外卖 Setmeal 套餐模型，扩展库存与销量）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("bundle")
@Schema(description = "组合套装实体")
public class Bundle implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "套装 ID")
    private Long id;

    @Schema(description = "所属类目 ID")
    private Long categoryId;

    @Schema(description = "组合套装名称")
    private String name;

    @Schema(description = "套装打包优惠价（元）")
    private BigDecimal price;

    @Schema(description = "可售库存数量")
    private Integer stock;

    @Schema(description = "累计销量")
    private Integer sales;

    @Schema(description = "上架状态：1 上架在售，0 已下架")
    private Integer status;

    @Schema(description = "套装权益与内容描述")
    private String description;

    @Schema(description = "套装封面图 URL")
    private String image;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Long createUser;
    private Long updateUser;
}
