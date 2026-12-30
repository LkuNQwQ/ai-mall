package com.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.annotation.AutoFill;
import com.mall.entity.KnowledgeDoc;
import com.mall.enumeration.OperationType;
import org.apache.ibatis.annotations.Mapper;

/**
 * RAG 商城知识库文档持久层接口
 */
@Mapper
public interface KnowledgeDocMapper extends BaseMapper<KnowledgeDoc> {

    @AutoFill(OperationType.INSERT)
    default int insertWithAutoFill(KnowledgeDoc doc) {
        return insert(doc);
    }

    @AutoFill(OperationType.UPDATE)
    default int updateByIdWithAutoFill(KnowledgeDoc doc) {
        return updateById(doc);
    }
}
