package com.mall.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 商家后台登录成功响应视图
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商家登录响应 VO")
public class MerchantLoginVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商家账号主键 ID")
    private Long id;

    @Schema(description = "登录用户名")
    private String username;

    @Schema(description = "运营人员姓名")
    private String name;

    @Schema(description = "商家端 JWT 令牌")
    private String token;
}
