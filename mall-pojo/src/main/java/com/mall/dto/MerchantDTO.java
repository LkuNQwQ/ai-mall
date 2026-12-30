package com.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 新增或修改商家运营人员请求参数
 */
@Data
@Schema(description = "商家账号新增/编辑 DTO")
public class MerchantDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键 ID（修改时必传）")
    private Long id;

    @Schema(description = "登录用户名")
    private String username;

    @Schema(description = "运营人员姓名")
    private String name;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "性别：1 男，0 女")
    private String sex;

    @Schema(description = "身份证件号")
    private String idNumber;
}
