package com.realproject.aicoach.knowledge.service.impl;

import com.realproject.aicoach.knowledge.dto.CreateKnowledgeDocumentRequest;
import com.realproject.aicoach.knowledge.dto.UpdateKnowledgeDocumentRequest;
import com.realproject.aicoach.knowledge.entity.KnowledgeDocument;
import com.realproject.aicoach.knowledge.entity.KnowledgeDocumentChunk;
import com.realproject.aicoach.knowledge.exception.KnowledgeErrorCode;
import com.realproject.aicoach.knowledge.exception.KnowledgeException;
import com.realproject.aicoach.knowledge.ingestion.KnowledgeDocumentIngestionPipeline;
import com.realproject.aicoach.knowledge.mapper.KnowledgeDocumentChunkMapper;
import com.realproject.aicoach.knowledge.mapper.KnowledgeDocumentMapper;
import com.realproject.aicoach.knowledge.service.KnowledgeDocumentService;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class KnowledgeDocumentServiceImpl implements KnowledgeDocumentService {

    private final KnowledgeDocumentMapper mapper;
    private final KnowledgeDocumentChunkMapper chunkMapper;
    private final KnowledgeDocumentIngestionPipeline ingestionPipeline;

    public KnowledgeDocumentServiceImpl(KnowledgeDocumentMapper mapper,
                                        KnowledgeDocumentChunkMapper chunkMapper,
                                        KnowledgeDocumentIngestionPipeline ingestionPipeline) {
        this.mapper = mapper;
        this.chunkMapper = chunkMapper;
        this.ingestionPipeline = ingestionPipeline;
    }

    @Override
    public List<KnowledgeDocument> findAll(Long userId) {
        return mapper.findAll(userId);
    }

    @Override
    public KnowledgeDocument findById(Long userId, Long id) {
        KnowledgeDocument document = mapper.findByIdAndUserId(id, userId);
        if (document == null) {
            throw new KnowledgeException(KnowledgeErrorCode.DOCUMENT_NOT_FOUND,
                    HttpStatus.NOT_FOUND, "Document not found: " + id);
        }
        return document;
    }

    @Override
    public KnowledgeDocument update(
            Long userId, Long id, UpdateKnowledgeDocumentRequest request) {
        KnowledgeDocument knowledgeDocument = new KnowledgeDocument();
        BeanUtils.copyProperties(request, knowledgeDocument);
        knowledgeDocument.setId(id);
        knowledgeDocument.setUserId(userId);
        int affected = mapper.update(knowledgeDocument);
        if (affected == 0) {
            throw new KnowledgeException(KnowledgeErrorCode.DOCUMENT_NOT_FOUND,
                    HttpStatus.NOT_FOUND, "Document not found: " + id);
        }
        return mapper.findByIdAndUserId(id, userId);
    }

    @Override
    public void delete(Long userId, Long id) {
        if (mapper.deleteByIdAndUserId(id, userId) == 0) {
            throw new KnowledgeException(KnowledgeErrorCode.DOCUMENT_NOT_FOUND,
                    HttpStatus.NOT_FOUND, "Document not found: " + id);
        }
    }

    @Override
    public KnowledgeDocument create(
            Long userId, @Valid CreateKnowledgeDocumentRequest request) {
        KnowledgeDocument knowledgeDocument = new KnowledgeDocument();
        BeanUtils.copyProperties(request, knowledgeDocument);
        knowledgeDocument.setUserId(userId);
        return mapper.insertAndReturn(knowledgeDocument);
    }

    @Transactional
    @Override
    public KnowledgeDocument upload(Long userId, MultipartFile file) {
        return ingestionPipeline.ingest(userId, file);
    }

    @Override
    public List<KnowledgeDocumentChunk> findChunks(Long userId, Long documentId) {
        findById(userId, documentId);
        return chunkMapper.findByDocumentIdAndUserId(documentId, userId);
    }
}
