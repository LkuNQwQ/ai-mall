package com.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商家端维护 RAG 商城知识库请求参数
 */
@Data
@Schema(description = "RAG 知识库文档维护 DTO")
public class KnowledgeDocDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "知识文档 ID（修改时必传）")
    private Long id;

    @Schema(description = "知识类型：AFTER_SALE / SHIPPING / MEMBER / GUIDE", example = "AFTER_SALE")
    private String docType;

    @Schema(description = "知识标题", example = "7天无理由退换货政策")
    private String title;

    @Schema(description = "知识正文内容")
    private String content;

    @Schema(description = "是否启用：1 启用，0 禁用", example = "1")
    private Integer status = 1;
}
