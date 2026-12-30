package com.mall.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 商品销量 Top10 排行榜响应视图
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "销量 Top10 报表 VO")
public class SalesTop10ReportVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品名称列表，逗号分隔")
    private String nameList;

    @Schema(description = "对应销量列表，逗号分隔")
    private String numberList;
}
