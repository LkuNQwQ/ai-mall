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
 * Spring AI RAG 商城知识库文档实体
 * <p>用于持久化存储售后政策、退换货规则、发货时效、会员权益、商品百科等非结构化知识，由商家后台维护并同步写入向量库供 AI 智能客服检索增强。</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("knowledge_doc")
@Schema(description = "RAG 商城知识库文档实体")
public class KnowledgeDoc implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "知识文档 ID")
    private Long id;

    @Schema(description = "知识分类（如：AFTER_SALE 售后政策、SHIPPING 物流配送、MEMBER 会员权益、GUIDE 选购指南）")
    private String docType;

    @Schema(description = "知识标题")
    private String title;

    @Schema(description = "知识正文内容（切分后向量化存储）")
    private String content;

    @Schema(description = "是否启用纳入 RAG 检索：1 启用，0 禁用")
    private Integer status;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Long createUser;
    private Long updateUser;
}
