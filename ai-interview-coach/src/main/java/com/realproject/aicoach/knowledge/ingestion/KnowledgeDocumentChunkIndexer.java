package com.realproject.aicoach.knowledge.ingestion;

import com.realproject.aicoach.ai.embedding.EmbeddingService;
import com.realproject.aicoach.knowledge.chunk.TextChunker;
import com.realproject.aicoach.knowledge.entity.KnowledgeDocumentChunk;
import com.realproject.aicoach.knowledge.exception.KnowledgeErrorCode;
import com.realproject.aicoach.knowledge.exception.KnowledgeException;
import com.realproject.aicoach.knowledge.mapper.KnowledgeDocumentChunkMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** 将文档正文分块、向量化并写入知识片段表。 */
@Component
public class KnowledgeDocumentChunkIndexer {

    private final KnowledgeDocumentChunkMapper chunkMapper;
    private final TextChunker textChunker;
    private final EmbeddingService embeddingService;

    public KnowledgeDocumentChunkIndexer(KnowledgeDocumentChunkMapper chunkMapper,
                                         TextChunker textChunker,
                                         EmbeddingService embeddingService) {
        this.chunkMapper = chunkMapper;
        this.textChunker = textChunker;
        this.embeddingService = embeddingService;
    }

    public void index(Long documentId, String content) {
        List<String> chunks = textChunker.split(content);
        if (chunks.isEmpty()) {
            throw new KnowledgeException(KnowledgeErrorCode.DOCUMENT_CHUNK_FAILED,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No text chunks were generated");
        }

        List<KnowledgeDocumentChunk> entities = new ArrayList<>(chunks.size());
        for (int i = 0; i < chunks.size(); i++) {
            String chunk = chunks.get(i);
            entities.add(KnowledgeDocumentChunk.builder()
                    .documentId(documentId)
                    .chunkIndex(i)
                    .content(chunk)
                    .tokenCount(textChunker.estimateTokenCount(chunk))
                    .embedding(embeddingService.embedAsPgVector(chunk))
                    .build());
        }
        chunkMapper.insertBatch(entities);
    }
}
