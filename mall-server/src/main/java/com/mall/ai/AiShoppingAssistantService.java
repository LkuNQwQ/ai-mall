package com.mall.ai;

import com.mall.context.BaseContext;
import com.mall.dto.AiChatRequestDTO;
import com.mall.vo.AiChatResponseVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Spring AI 1.0 智能导购与 RAG 客服核心编排服务
 * <p>整合三大能力：多轮会话记忆（ChatMemory）+ 向量知识库增强检索（RAG / QuestionAnswerAdvisor）+ 业务工具调用（@Tool Function Calling）。</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiShoppingAssistantService {

    private final ChatClient mallChatClient;
    private final ChatMemory chatMemory;
    private final VectorStore vectorStore;
    private final MallAiTools mallAiTools;
    private final MallRagService mallRagService;

    /**
     * 同步智能导购对话（返回 AI 回复与本次命中的 RAG 知识参考标题）
     */
    public AiChatResponseVO chat(AiChatRequestDTO request) {
        Long userId = BaseContext.getCurrentId();
        String sessionId = resolveSessionId(request.getSessionId(), userId);
        String userMessage = request.getMessage();

        // 1. 检索相关知识片段用于展示参考来源（并在向量库未就绪时作为降级上下文注入）
        List<Document> relevantDocs = mallRagService.retrieveRelevantDocuments(userMessage, 4);
        List<String> references = relevantDocs.stream()
                .map(doc -> doc.getMetadata().get("title"))
                .filter(Objects::nonNull)
                .map(Object::toString)
                .distinct()
                .toList();

        // 2. 组装 ChatClient Prompt（绑定会话记忆 ID、业务 Tool、RAG 增强与用户上下文）
        ChatClient.ChatClientRequestSpec promptSpec = buildPromptSpec(sessionId, userMessage, userId, relevantDocs);
        String reply = promptSpec.call().content();

        return AiChatResponseVO.builder()
                .sessionId(sessionId)
                .reply(reply)
                .ragReferences(references)
                .build();
    }

    /**
     * SSE 流式智能导购对话（实时逐字输出，大幅降低前端首字响应延迟）
     */
    public Flux<String> chatStream(String sessionId, String message) {
        Long userId = BaseContext.getCurrentId();
        String resolvedSessionId = resolveSessionId(sessionId, userId);
        List<Document> relevantDocs = mallRagService.retrieveRelevantDocuments(message, 4);

        return buildPromptSpec(resolvedSessionId, message, userId, relevantDocs)
                .stream()
                .content();
    }

    /**
     * 清空指定会话的多轮上下文记忆
     */
    public void clearMemory(String sessionId) {
        Long userId = BaseContext.getCurrentId();
        String resolvedSessionId = resolveSessionId(sessionId, userId);
        chatMemory.clear(resolvedSessionId);
        log.info("已清空 AI 导购会话记忆：sessionId={}", resolvedSessionId);
    }

    private ChatClient.ChatClientRequestSpec buildPromptSpec(
            String sessionId, String userMessage, Long userId, List<Document> fallbackDocs) {

        String enrichedUserPrompt = userMessage;
        ChatClient.ChatClientRequestSpec spec = mallChatClient.prompt()
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, sessionId))
                .tools(mallAiTools)
                .toolContext(userId != null ? Map.of(MallAiTools.CTX_USER_ID, userId) : Map.of());

        if (mallRagService.isVectorIndexReady()) {
            // 向量索引就绪时，直接使用 Spring AI 官方 QuestionAnswerAdvisor 执行向量 RAG 检索注入
            QuestionAnswerAdvisor qaAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
                    .searchRequest(SearchRequest.builder().topK(4).similarityThreshold(0.50).build())
                    .build();
            spec = spec.advisors(qaAdvisor);
        } else if (!fallbackDocs.isEmpty()) {
            // 未开启 Embedding 向量库时，注入本地关键词命中的商城知识上下文
            String contextBlock = fallbackDocs.stream()
                    .map(Document::getText)
                    .collect(Collectors.joining("\n---\n"));
            enrichedUserPrompt = "以下是商城官方知识库参考资料：\n" + contextBlock + "\n\n用户问题：" + userMessage;
        }

        return spec.user(enrichedUserPrompt);
    }

    private String resolveSessionId(String sessionId, Long userId) {
        if (StringUtils.hasText(sessionId)) {
            return sessionId;
        }
        return "mall-user-" + (userId != null ? userId : "guest");
    }
}
