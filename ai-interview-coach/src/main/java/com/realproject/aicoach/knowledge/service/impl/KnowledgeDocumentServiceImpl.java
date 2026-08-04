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
    public List<KnowledgeDocument> findAll() {
        return mapper.findAll();
    }

    @Override
    public KnowledgeDocument findById(Long id) {
        KnowledgeDocument document = mapper.findById(id);
        if (document == null) {
            throw new KnowledgeException(KnowledgeErrorCode.DOCUMENT_NOT_FOUND,
                    HttpStatus.NOT_FOUND, "Document not found: " + id);
        }
        return document;
    }

    @Override
    public KnowledgeDocument update(Long id, UpdateKnowledgeDocumentRequest request) {
        KnowledgeDocument knowledgeDocument = new KnowledgeDocument();
        BeanUtils.copyProperties(request, knowledgeDocument);
        knowledgeDocument.setId(id);
        int affected = mapper.update(knowledgeDocument);
        if (affected == 0) {
            throw new KnowledgeException(KnowledgeErrorCode.DOCUMENT_NOT_FOUND,
                    HttpStatus.NOT_FOUND, "Document not found: " + id);
        }
        return mapper.findById(id);
    }

    @Override
    public void delete(Long id) {
        if (mapper.deleteById(id) == 0) {
            throw new KnowledgeException(KnowledgeErrorCode.DOCUMENT_NOT_FOUND,
                    HttpStatus.NOT_FOUND, "Document not found: " + id);
        }
    }

    @Override
    public KnowledgeDocument create(@Valid CreateKnowledgeDocumentRequest request) {
        KnowledgeDocument knowledgeDocument = new KnowledgeDocument();
        BeanUtils.copyProperties(request, knowledgeDocument);
        return mapper.insertAndReturn(knowledgeDocument);
    }

    @Transactional
    @Override
    public KnowledgeDocument upload(MultipartFile file) {
        return ingestionPipeline.ingest(file);
    }

    @Override
    public List<KnowledgeDocumentChunk> findChunks(Long documentId) {
        return chunkMapper.findByDocumentId(documentId);
    }
}
