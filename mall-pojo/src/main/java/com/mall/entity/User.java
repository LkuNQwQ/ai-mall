package com.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商城客户端会员实体（支持微信小程序登录与手机号快捷登录）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("mall_user")
@Schema(description = "商城客户端会员实体")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "会员 ID")
    private Long id;

    @Schema(description = "微信用户唯一 OpenID")
    private String openid;

    @Schema(description = "会员昵称")
    private String name;

    @Schema(description = "绑定手机号")
    private String phone;

    @Schema(description = "性别：1 男，0 女")
    private String sex;

    @Schema(description = "会员头像 URL")
    private String avatar;

    @Schema(description = "注册时间")
    private LocalDateTime createTime;
}
