package com.mall.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 客户端会员登录响应视图
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "客户端登录响应 VO")
public class UserLoginVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "会员主键 ID")
    private Long id;

    @Schema(description = "微信 OpenID")
    private String openid;

    @Schema(description = "会员昵称")
    private String name;

    @Schema(description = "客户端 JWT 令牌")
    private String token;
}
