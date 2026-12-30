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
import java.time.LocalDateTime;

/**
 * 商城商品类目实体（对应原苍穹外卖 Category 分类模型）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("category")
@Schema(description = "商品类目实体")
public class Category implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 类目类型：普通单品分类 */
    public static final Integer TYPE_PRODUCT = 1;
    /** 类目类型：组合套装/礼包分类 */
    public static final Integer TYPE_BUNDLE = 2;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键 ID")
    private Long id;

    @Schema(description = "类目类型：1 普通商品类目，2 组合套装类目")
    private Integer type;

    @Schema(description = "类目名称")
    private String name;

    @Schema(description = "排序权重（越小越靠前）")
    private Integer sort;

    @Schema(description = "类目状态：1 启用，0 禁用")
    private Integer status;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Long createUser;
    private Long updateUser;
}
