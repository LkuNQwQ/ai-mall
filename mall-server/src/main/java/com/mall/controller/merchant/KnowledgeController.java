package com.mall.controller.merchant;

import com.mall.ai.MallRagService;
import com.mall.dto.KnowledgeDocDTO;
import com.mall.entity.KnowledgeDoc;
import com.mall.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商家端 - Spring AI RAG 商城知识库管理接口
 */
@RestController
@RequestMapping("/merchant/knowledge")
@Tag(name = "商家端-AI RAG 知识库管理")
@RequiredArgsConstructor
public class KnowledgeController {

    private final MallRagService mallRagService;

    @GetMapping("/list")
    @Operation(summary = "查询全部 RAG 知识库文档")
    public Result<List<KnowledgeDoc>> list() {
        return Result.success(mallRagService.listAllDocs());
    }

    @PostMapping
    @Operation(summary = "新增知识库文档并增量向量化")
    public Result<Void> save(@RequestBody KnowledgeDocDTO dto) {
        mallRagService.saveDoc(dto);
        return Result.success();
    }

    @PutMapping
    @Operation(summary = "修改知识库文档并刷新向量")
    public Result<Void> update(@RequestBody KnowledgeDocDTO dto) {
        mallRagService.updateDoc(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除指定知识库文档")
    public Result<Void> delete(@PathVariable Long id) {
        mallRagService.deleteDoc(id);
        return Result.success();
    }

    @PostMapping("/reindex")
    @Operation(summary = "全量重建商品与售后政策 RAG 向量索引", description = "将全部在售商品详情与启用知识文档重新嵌入写入向量库")
    public Result<Integer> reindex() {
        return Result.success(mallRagService.rebuildVectorIndex());
    }
}
