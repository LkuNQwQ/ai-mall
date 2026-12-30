package com.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品类目分页查询参数
 */
@Data
@Schema(description = "商品类目分页查询 DTO")
public class CategoryPageQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "页码", example = "1")
    private int page = 1;

    @Schema(description = "每页条数", example = "10")
    private int pageSize = 10;

    @Schema(description = "类目名称模糊搜索")
    private String name;

    @Schema(description = "类目类型：1 商品类目，2 套装类目")
    private Integer type;
}
