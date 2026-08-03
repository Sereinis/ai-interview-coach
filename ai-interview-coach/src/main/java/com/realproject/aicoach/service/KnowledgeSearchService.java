package com.realproject.aicoach.service;

import com.realproject.aicoach.dto.KnowledgeSearchRequest;
import com.realproject.aicoach.dto.KnowledgeSearchResult;
import com.realproject.aicoach.mapper.KnowledgeDocumentChunkMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/** 将查询文本向量化，并在 PGVector 中检索最相似的知识片段。 */
@Service
public class KnowledgeSearchService {

    private final EmbeddingService embeddingService;
    private final KnowledgeDocumentChunkMapper chunkMapper;

    public KnowledgeSearchService(EmbeddingService embeddingService,
                                  KnowledgeDocumentChunkMapper chunkMapper) {
        this.embeddingService = embeddingService;
        this.chunkMapper = chunkMapper;
    }

    /**
    * 搜索知识文档返回相似知识文档列表
    * @param request 搜索请求
    * @return 相似知识文档列表
    */
    public List<KnowledgeSearchResult> search(KnowledgeSearchRequest request) {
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
        String queryEmbedding = embeddingService.embedAsPgVector(request.query().trim());
        return chunkMapper.searchSimilar(queryEmbedding, topK, minScore);
    }
}
