package com.realproject.aicoach.knowledge.mapper;

import com.realproject.aicoach.knowledge.entity.KnowledgeDocumentChunk;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface KnowledgeDocumentChunkMapper {

    int insertBatch(@Param("chunks") List<KnowledgeDocumentChunk> chunks);

    List<KnowledgeDocumentChunk> findByDocumentIdAndUserId(
            @Param("documentId") Long documentId,
            @Param("userId") Long userId);

    List<com.realproject.aicoach.rag.dto.KnowledgeSearchResult> searchSimilar(
            @Param("embedding") String embedding,
            @Param("userId") Long userId,
            @Param("topK") int topK,
            @Param("minScore") double minScore);
}

