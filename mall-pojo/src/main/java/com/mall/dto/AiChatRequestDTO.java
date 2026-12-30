package com.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * Spring AI 客户端智能导购与售后 RAG 对话请求参数
 */
@Data
@Schema(description = "AI 智能导购对话请求 DTO")
public class AiChatRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "会话 ID（用于多轮对话记忆隔离，未传时默认按当前用户 ID 维度隔离）", example = "session-user-1")
    private String sessionId;

    @Schema(description = "用户输入的自然语言提问", example = "帮我推荐一款 500 元以内的蓝牙降噪耳机，顺便告诉我支持几天无理由退货？")
    private String message;
}
