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

/**
 * 客户端会员收货地址簿实体（完整复用原收货地址模型）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("address_book")
@Schema(description = "会员收货地址实体")
public class AddressBook implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "所属会员 ID")
    private Long userId;

    @Schema(description = "收货人姓名")
    private String consignee;

    @Schema(description = "收货人手机号")
    private String phone;

    @Schema(description = "性别：1 先生，0 女士")
    private String sex;

    @Schema(description = "省级区划编码")
    private String provinceCode;

    @Schema(description = "省级名称")
    private String provinceName;

    @Schema(description = "市级区划编码")
    private String cityCode;

    @Schema(description = "市级名称")
    private String cityName;

    @Schema(description = "区县区划编码")
    private String districtCode;

    @Schema(description = "区县名称")
    private String districtName;

    @Schema(description = "详细街道门牌地址")
    private String detail;

    @Schema(description = "地址标签（如：家、公司、学校）")
    private String label;

    @Schema(description = "是否默认地址：1 是，0 否")
    private Integer isDefault;
}
