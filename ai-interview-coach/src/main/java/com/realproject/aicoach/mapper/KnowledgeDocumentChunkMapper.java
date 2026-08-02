package com.realproject.aicoach.mapper;

import com.realproject.aicoach.entity.KnowledgeDocumentChunk;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface KnowledgeDocumentChunkMapper {

    int insertBatch(@org.apache.ibatis.annotations.Param("chunks") List<KnowledgeDocumentChunk> chunks);

    List<KnowledgeDocumentChunk> findByDocumentId(Long documentId);
}
