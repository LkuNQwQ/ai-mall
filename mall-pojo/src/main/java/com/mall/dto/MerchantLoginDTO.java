package com.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商家后台登录请求参数
 */
@Data
@Schema(description = "商家后台登录请求 DTO")
public class MerchantLoginDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商家登录用户名", example = "admin")
    private String username;

    @Schema(description = "登录密码", example = "123456")
    private String password;
}
