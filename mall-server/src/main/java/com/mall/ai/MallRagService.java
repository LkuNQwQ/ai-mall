package com.mall.ai;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.constant.StatusConstant;
import com.mall.dto.KnowledgeDocDTO;
import com.mall.entity.KnowledgeDoc;
import com.mall.entity.Product;
import com.mall.mapper.KnowledgeDocMapper;
import com.mall.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.BeanUtils;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Spring AI RAG 商城知识库管理与向量检索服务
 * <p>
 * 核心能力：
 * 1. 应用启动时自动将数据库中的「售后政策/发货规则/FAQ」和「在售商品详情」转为 {@link Document} 写入向量库；
 * 2. 支持商家后台增删改知识文档后手动或自动触发向量索引重建；
 * 3. 若本地开发未配置真实 Embedding API Key，自动捕获向量化异常并优雅降级为数据库关键词检索，保障服务零报错启动。
 * </p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MallRagService implements ApplicationRunner {

    private final KnowledgeDocMapper knowledgeDocMapper;
    private final ProductMapper productMapper;
    private final VectorStore vectorStore;

    /** 标识当前向量库是否已成功完成 Embedding 建索 */
    private final AtomicBoolean vectorIndexReady = new AtomicBoolean(false);

    @Override
    public void run(ApplicationArguments args) {
        try {
            int indexedCount = rebuildVectorIndex();
            log.info("Spring AI RAG 向量知识库初始化完成，共写入 {} 篇文档。", indexedCount);
        } catch (Exception e) {
            vectorIndexReady.set(false);
            log.warn("启动时构建 Embedding 向量索引失败（如尚未配置有效 API Key 属正常现象），已自动切换至数据库关键词 RAG 降级检索模式：{}",
                    e.getMessage());
        }
    }

    /**
     * 查询全部知识库文档（供商家端管理页面展示）
     */
    public List<KnowledgeDoc> listAllDocs() {
        return knowledgeDocMapper.selectList(
                new LambdaQueryWrapper<KnowledgeDoc>().orderByDesc(KnowledgeDoc::getUpdateTime));
    }

    /**
     * 新增知识文档并尝试增量写入向量库
     */
    public void saveDoc(KnowledgeDocDTO dto) {
        KnowledgeDoc doc = new KnowledgeDoc();
        BeanUtils.copyProperties(dto, doc);
        if (doc.getStatus() == null) {
            doc.setStatus(StatusConstant.ENABLE);
        }
        knowledgeDocMapper.insertWithAutoFill(doc);
        tryIndexSingleDoc(doc);
    }

    /**
     * 更新知识文档并刷新向量库
     */
    public void updateDoc(KnowledgeDocDTO dto) {
        KnowledgeDoc doc = new KnowledgeDoc();
        BeanUtils.copyProperties(dto, doc);
        knowledgeDocMapper.updateByIdWithAutoFill(doc);
        tryIndexSingleDoc(doc);
    }

    /**
     * 删除知识文档
     */
    public void deleteDoc(Long id) {
        knowledgeDocMapper.deleteById(id);
    }

    /**
     * 全量重建商城 RAG 向量索引（涵盖售后知识库文档 + 全部在售商品详情）
     *
     * @return 成功写入向量库的文档总数
     */
    public int rebuildVectorIndex() {
        List<Document> documents = new ArrayList<>();

        // 1. 加载启用的售后政策、物流配送、会员权益知识文档
        List<KnowledgeDoc> knowledgeDocs = knowledgeDocMapper.selectList(
                new LambdaQueryWrapper<KnowledgeDoc>().eq(KnowledgeDoc::getStatus, StatusConstant.ENABLE));
        for (KnowledgeDoc kdoc : knowledgeDocs) {
            documents.add(toKnowledgeDocument(kdoc));
        }

        // 2. 加载在售商品详情文档，让 RAG 可直接回答商品参数与选购对比问题
        List<Product> products = productMapper.selectList(
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, StatusConstant.ENABLE));
        for (Product product : products) {
            documents.add(toProductDocument(product));
        }

        if (!documents.isEmpty()) {
            vectorStore.add(documents);
            vectorIndexReady.set(true);
        }
        return documents.size();
    }

    /**
     * 当前向量索引是否就绪
     */
    public boolean isVectorIndexReady() {
        return vectorIndexReady.get();
    }

    /**
     * 根据用户提问检索最相关的商城知识片段（向量检索优先，未配置 Embedding Key 时自动降级至关键词匹配）
     */
    public List<Document> retrieveRelevantDocuments(String query, int topK) {
        if (vectorIndexReady.get()) {
            try {
                SearchRequest searchRequest = SearchRequest.builder()
                        .query(query)
                        .topK(topK)
                        .similarityThreshold(0.50)
                        .build();
                List<Document> hits = vectorStore.similaritySearch(searchRequest);
                if (hits != null && !hits.isEmpty()) {
                    return hits;
                }
            } catch (Exception e) {
                log.warn("向量相似度检索异常，降级为关键词检索：{}", e.getMessage());
            }
        }
        return fallbackKeywordRetrieve(query, topK);
    }

    private void tryIndexSingleDoc(KnowledgeDoc doc) {
        if (!StatusConstant.ENABLE.equals(doc.getStatus())) {
            return;
        }
        try {
            vectorStore.add(List.of(toKnowledgeDocument(doc)));
            vectorIndexReady.set(true);
        } catch (Exception e) {
            log.warn("单篇知识文档增量向量化失败（可在配置 API Key 后点击重建索引）：{}", e.getMessage());
        }
    }

    private Document toKnowledgeDocument(KnowledgeDoc doc) {
        String text = "【" + doc.getDocType() + "】" + doc.getTitle() + "\n" + doc.getContent();
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("source", "knowledge_doc");
        metadata.put("docId", doc.getId());
        metadata.put("docType", doc.getDocType());
        metadata.put("title", doc.getTitle());
        return new Document("knowledge-" + doc.getId(), text, metadata);
    }

    private Document toProductDocument(Product product) {
        String text = String.format(
                "商品名称：%s | 品牌：%s | 价格：%.2f元 | 库存：%d件 | 卖点：%s | 详情：%s",
                product.getName(),
                product.getBrand() == null ? "官方严选" : product.getBrand(),
                product.getPrice(),
                product.getStock() == null ? 0 : product.getStock(),
                product.getSubtitle() == null ? "" : product.getSubtitle(),
                product.getDescription() == null ? "" : product.getDescription()
        );
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("source", "product");
        metadata.put("productId", product.getId());
        metadata.put("title", "商品百科-" + product.getName());
        return new Document("product-" + product.getId(), text, metadata);
    }

    /**
     * 降级策略：基于关键词命中打分的本地 RAG 文本检索
     */
    private List<Document> fallbackKeywordRetrieve(String query, int topK) {
        if (!StringUtils.hasText(query)) {
            return Collections.emptyList();
        }
        List<KnowledgeDoc> allDocs = knowledgeDocMapper.selectList(
                new LambdaQueryWrapper<KnowledgeDoc>().eq(KnowledgeDoc::getStatus, StatusConstant.ENABLE));
        List<Document> matched = new ArrayList<>();
        for (KnowledgeDoc doc : allDocs) {
            if (isRoughlyMatched(query, doc.getTitle()) || isRoughlyMatched(query, doc.getContent())) {
                matched.add(toKnowledgeDocument(doc));
            }
        }
        if (matched.isEmpty() && !allDocs.isEmpty()) {
            // 若无直接词面命中，提供基础售后政策作为保底上下文
            allDocs.stream().limit(Math.min(2, topK)).map(this::toKnowledgeDocument).forEach(matched::add);
        }
        return matched.stream().limit(topK).toList();
    }

    private boolean isRoughlyMatched(String query, String target) {
        if (!StringUtils.hasText(target)) {
            return false;
        }
        String[] keywords = {"退货", "换货", "售后", "运费", "包邮", "发货", "物流", "发票", "质保", "会员", "保修", "退款"};
        for (String kw : keywords) {
            if (query.contains(kw) && target.contains(kw)) {
                return true;
            }
        }
        return target.contains(query);
    }
}
