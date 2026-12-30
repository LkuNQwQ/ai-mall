package com.mall.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 客户端查看组合套装内商品简览视图
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "套装内商品项 VO")
public class BundleProductItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long productId;
    private String name;
    private Integer copies;
    private String image;
    private String description;
}
