package com.mall.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 热销商品销量统计投影 DTO（用于 Top10 聚合查询）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GoodsSalesDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 商品或套装名称 */
    private String name;
    /** 累计销售件数 */
    private Integer number;
}
