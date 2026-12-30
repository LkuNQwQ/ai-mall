package com.mall.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 营业额统计趋势图响应视图
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "营业额统计 VO")
public class TurnoverReportVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "日期序列，英文逗号分隔")
    private String dateList;

    @Schema(description = "每日营业额序列，英文逗号分隔")
    private String turnoverList;
}
