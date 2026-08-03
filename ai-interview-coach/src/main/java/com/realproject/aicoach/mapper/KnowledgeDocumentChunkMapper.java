package com.realproject.aicoach.mapper;

import com.realproject.aicoach.entity.KnowledgeDocumentChunk;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface KnowledgeDocumentChunkMapper {

    int insertBatch(@Param("chunks") List<KnowledgeDocumentChunk> chunks);

    List<KnowledgeDocumentChunk> findByDocumentId(Long documentId);

    List<com.realproject.aicoach.dto.KnowledgeSearchResult> searchSimilar(
            @Param("embedding") String embedding,
            @Param("topK") int topK,
            @Param("minScore") double minScore);
}
