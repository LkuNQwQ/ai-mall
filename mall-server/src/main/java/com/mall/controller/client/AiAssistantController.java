package com.mall.controller.client;

import com.mall.ai.AiShoppingAssistantService;
import com.mall.dto.AiChatRequestDTO;
import com.mall.result.Result;
import com.mall.vo.AiChatResponseVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

/**
 * 客户端 - Spring AI 智能导购与 RAG 售后客服接口
 */
@RestController
@RequestMapping("/client/ai")
@Tag(name = "客户端-Spring AI 智能导购与客服")
@RequiredArgsConstructor
public class AiAssistantController {

    private final AiShoppingAssistantService assistantService;

    @PostMapping("/chat")
    @Operation(
            summary = "AI 智能导购同步对话",
            description = "集成多轮会话记忆、RAG 售后/商品知识库检索与 Function Calling（查商品、推套装、查个人订单、自动加购）"
    )
    public Result<AiChatResponseVO> chat(@RequestBody AiChatRequestDTO requestDTO) {
        return Result.success(assistantService.chat(requestDTO));
    }

    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "AI 智能导购 SSE 流式对话", description = "以 Server-Sent Events 逐字流式返回 AI 回复")
    public Flux<String> chatStream(
            @RequestParam(required = false) String sessionId,
            @RequestParam String message) {
        return assistantService.chatStream(sessionId, message);
    }

    @DeleteMapping("/memory/{sessionId}")
    @Operation(summary = "清空指定会话的多轮上下文记忆")
    public Result<Void> clearMemory(@PathVariable String sessionId) {
        assistantService.clearMemory(sessionId);
        return Result.success();
    }
}
