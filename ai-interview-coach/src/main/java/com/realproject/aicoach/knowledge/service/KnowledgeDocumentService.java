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

    List<KnowledgeDocument> findAll(Long userId);

    KnowledgeDocument findById(Long userId, Long id);

    KnowledgeDocument update(Long userId, Long id, UpdateKnowledgeDocumentRequest request);

    void delete(Long userId, Long id);

    KnowledgeDocument create(Long userId, CreateKnowledgeDocumentRequest request);

    KnowledgeDocument upload(Long userId, MultipartFile file);

    List<KnowledgeDocumentChunk> findChunks(Long userId, Long documentId);
}
