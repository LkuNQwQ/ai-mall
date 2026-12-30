package com.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商家修改自身登录密码请求参数
 */
@Data
@Schema(description = "商家修改密码 DTO")
public class PasswordEditDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "原密码")
    private String oldPassword;

    @Schema(description = "新密码")
    private String newPassword;
}
