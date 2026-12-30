package com.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 客户端会员登录请求参数（支持微信小程序 code 登录或开发环境手机号快捷登录）
 */
@Data
@Schema(description = "客户端会员登录 DTO")
public class UserLoginDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "微信小程序登录临时凭证 code（与 phone 二选一）")
    private String code;

    @Schema(description = "手机号快捷登录（开发联调或 H5 端使用）", example = "13800138000")
    private String phone;

    @Schema(description = "用户昵称（新用户注册时可选）")
    private String nickname;
}
