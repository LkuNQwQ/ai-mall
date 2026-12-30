package com.mall.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Spring AI 智能导购对话响应视图
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI 智能导购响应 VO")
public class AiChatResponseVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "本次对话使用的会话 ID")
    private String sessionId;

    @Schema(description = "AI 导购助手生成的回复内容")
    private String reply;

    @Schema(description = "本次问答参考命中的 RAG 知识标题列表（用于可解释性展示）")
    private List<String> ragReferences;
}
