package com.realproject.aicoach.rag.retriever;

import com.realproject.aicoach.rag.dto.KnowledgeSearchRequest;
import com.realproject.aicoach.rag.dto.KnowledgeSearchResult;

import java.util.List;

/** RAG 获取相关知识片段的稳定接口，不暴露具体向量数据库实现。 */
public interface KnowledgeRetriever {
    List<KnowledgeSearchResult> search(Long userId, KnowledgeSearchRequest request);
}
