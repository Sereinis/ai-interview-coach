package com.realproject.aicoach.knowledge.service;

import com.realproject.aicoach.knowledge.dto.CreateKnowledgeDocumentRequest;
import com.realproject.aicoach.knowledge.dto.UpdateKnowledgeDocumentRequest;
import com.realproject.aicoach.knowledge.entity.KnowledgeDocument;
import com.realproject.aicoach.knowledge.entity.KnowledgeDocumentChunk;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 知识文档管理的业务能力边界。
 */
public interface KnowledgeDocumentService {

    List<KnowledgeDocument> findAll();

    KnowledgeDocument findById(Long id);

    KnowledgeDocument update(Long id, UpdateKnowledgeDocumentRequest request);

    void delete(Long id);

    KnowledgeDocument create(CreateKnowledgeDocumentRequest request);

    KnowledgeDocument upload(MultipartFile file);

    List<KnowledgeDocumentChunk> findChunks(Long documentId);
}
