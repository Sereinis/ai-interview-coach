package com.realproject.aicoach.rag.retriever.impl;

import com.realproject.aicoach.rag.dto.KnowledgeSearchRequest;
import com.realproject.aicoach.rag.dto.KnowledgeSearchResult;
import com.realproject.aicoach.rag.retriever.KnowledgeRetriever;
import com.realproject.aicoach.knowledge.mapper.KnowledgeDocumentChunkMapper;
import com.realproject.aicoach.ai.embedding.EmbeddingService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import com.realproject.aicoach.rag.exception.RagErrorCode;
import com.realproject.aicoach.rag.exception.RagException;

import java.util.List;

/** 将查询文本向量化，并在 PGVector 中检索最相似的知识片段。 */
@Service
public class PgVectorKnowledgeRetriever implements KnowledgeRetriever {

    private final EmbeddingService embeddingService;
    private final KnowledgeDocumentChunkMapper chunkMapper;

    public PgVectorKnowledgeRetriever(EmbeddingService embeddingService,
                                      KnowledgeDocumentChunkMapper chunkMapper) {
        this.embeddingService = embeddingService;
        this.chunkMapper = chunkMapper;
    }

    /**
    * 搜索知识文档返回相似知识文档列表
    * @param request 搜索请求
    * @return 相似知识文档列表
    */
    @Override
    public List<KnowledgeSearchResult> search(
            Long userId, KnowledgeSearchRequest request) {
        if (request == null || !StringUtils.hasText(request.query())) {
            throw new IllegalArgumentException("query must not be blank");
        }
        int topK = request.effectiveTopK();
        if (topK < 1 || topK > 10) {
            throw new IllegalArgumentException("topK must be between 1 and 10");
        }
        double minScore = request.effectiveMinScore();
        if (minScore < 0 || minScore > 1) {
            throw new IllegalArgumentException("minScore must be between 0 and 1");
        }
        try {
            String queryEmbedding = embeddingService.embedAsPgVector(request.query().trim());
            return chunkMapper.searchSimilar(queryEmbedding, userId, topK, minScore);
        } catch (RagException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new RagException(RagErrorCode.RAG_SEARCH_FAILED,
                    "知识库检索失败，请稍后重试。", exception);
        }
    }
}
