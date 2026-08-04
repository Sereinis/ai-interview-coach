package com.realproject.aicoach.rag.dto;

import java.time.LocalDateTime;

/** 返回给调用方的相似文本片段，不包含完整向量。 */
public record KnowledgeSearchResult(
        Long id,
        Long documentId,
        String documentTitle,
        Integer chunkIndex,
        String content,
        Integer tokenCount,
        Double score,
        LocalDateTime createdAt
) {
}
