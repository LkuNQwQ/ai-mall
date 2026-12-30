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
 * 商家后台运营人员/管理员实体（对应原苍穹外卖 Employee 员工模型）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("merchant")
@Schema(description = "商家后台账号实体")
public class Merchant implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键 ID")
    private Long id;

    @Schema(description = "登录用户名（唯一）")
    private String username;

    @Schema(description = "运营人员姓名")
    private String name;

    @Schema(description = "登录密码（MD5 密文）")
    private String password;

    @Schema(description = "联系手机号")
    private String phone;

    @Schema(description = "性别：1 男，0 女")
    private String sex;

    @Schema(description = "证件号")
    private String idNumber;

    @Schema(description = "账号状态：1 启用，0 禁用")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "创建人 ID")
    private Long createUser;

    @Schema(description = "修改人 ID")
    private Long updateUser;
}
