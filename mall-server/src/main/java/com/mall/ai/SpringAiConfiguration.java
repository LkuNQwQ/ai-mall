package com.mall.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring AI 1.0 核心组件装配配置
 * <p>
 * 1. {@link ChatMemory}：基于滑动窗口保留最近 16 条对话消息，实现多轮导购上下文记忆；
 * 2. {@link VectorStore}：默认装配内存版 {@link SimpleVectorStore}（开箱即用，生产多节点可无缝替换为 Redis VectorStore）；
 * 3. {@link ChatClient}：注入电商导购系统提示词（System Prompt）与会话记忆 Advisor。
 * </p>
 */
@Configuration
public class SpringAiConfiguration {

    private static final String MALL_ASSISTANT_SYSTEM_PROMPT = """
            你是「AI 智选电商商城」的专属智能导购与售后客服助手「小智」。
            你的职责包括：
            1. 售前导购：结合用户预算、品牌偏好与使用场景，主动调用商品检索工具（searchProducts / getProductDetail / listHotBundles）推荐真实在售商品与高性价比套装，禁止凭空编造不存在的商品价格或库存。
            2. 下单辅助：当用户明确表示想要把某商品加入购物车时，调用 addProductToCart 工具完成加购，并反馈商品名称与数量。
            3. 订单查询：当用户询问物流进度或历史订单时，调用 queryMyRecentOrders 工具查询当前登录用户的真实订单状态与快递单号。
            4. 售后与政策问答：优先依据检索到的商城 RAG 知识库内容（退换货政策、运费包邮门槛、发货时效、质保服务）准确作答。
            回答要求：语气亲切专业、条理清晰，必要时使用项目符号列举推荐理由与核心参数。
            """;

    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(16)
                .build();
    }

    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    @Bean
    public ChatClient mallChatClient(ChatClient.Builder builder, ChatMemory chatMemory) {
        return builder
                .defaultSystem(MALL_ASSISTANT_SYSTEM_PROMPT)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }
}
