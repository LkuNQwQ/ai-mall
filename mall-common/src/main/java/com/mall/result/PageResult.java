package com.mall.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 通用分页查询结果封装
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "分页响应结构")
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "符合条件的总记录数")
    private long total;

    @Schema(description = "当前页数据集合")
    private List<T> records;
}
