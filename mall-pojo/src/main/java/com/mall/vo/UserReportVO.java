package com.mall.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 会员增长统计响应视图
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "会员统计 VO")
public class UserReportVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String dateList;
    private String totalUserList;
    private String newUserList;
}
