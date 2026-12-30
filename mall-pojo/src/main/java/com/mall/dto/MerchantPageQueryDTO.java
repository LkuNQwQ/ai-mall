package com.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商家账号分页查询条件
 */
@Data
@Schema(description = "商家账号分页查询 DTO")
public class MerchantPageQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "运营人员姓名模糊查询")
    private String name;

    @Schema(description = "当前页码（从 1 开始）", example = "1")
    private int page = 1;

    @Schema(description = "每页条数", example = "10")
    private int pageSize = 10;
}
