package com.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品类目新增/编辑参数
 */
@Data
@Schema(description = "商品类目 DTO")
public class CategoryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "类目 ID（编辑时必传）")
    private Long id;

    @Schema(description = "类目类型：1 普通商品类目，2 组合套装类目", example = "1")
    private Integer type;

    @Schema(description = "类目名称", example = "数码配件")
    private String name;

    @Schema(description = "排序值", example = "1")
    private Integer sort;
}
