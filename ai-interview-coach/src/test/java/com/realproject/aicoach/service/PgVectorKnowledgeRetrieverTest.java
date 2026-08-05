package com.realproject.aicoach.service;

import com.realproject.aicoach.rag.dto.KnowledgeSearchRequest;
import com.realproject.aicoach.rag.dto.KnowledgeSearchResult;
import com.realproject.aicoach.knowledge.mapper.KnowledgeDocumentChunkMapper;
import com.realproject.aicoach.rag.retriever.impl.PgVectorKnowledgeRetriever;
import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import com.realproject.aicoach.ai.embedding.EmbeddingService;
import com.realproject.aicoach.ai.embedding.impl.SpringAiEmbeddingService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class PgVectorKnowledgeRetrieverTest {

    @Test
    void embedsQueryAndSearchesTopK() {
        EmbeddingModel model = mock(EmbeddingModel.class);
        when(model.embed(anyString())).thenReturn(new float[1024]);
        KnowledgeDocumentChunkMapper mapper = mock(KnowledgeDocumentChunkMapper.class);
        List<KnowledgeSearchResult> expected = List.of(
                new KnowledgeSearchResult(1L, 2L, "娴嬭瘯鏂囨。", 0, "Spring Boot", 2, 0.92, null));
        when(mapper.searchSimilar(anyString(), eq(7L), eq(3), eq(0.6)))
                .thenReturn(expected);

        PgVectorKnowledgeRetriever service = new PgVectorKnowledgeRetriever(new SpringAiEmbeddingService(model), mapper);
        List<KnowledgeSearchResult> actual = service.search(
                7L, new KnowledgeSearchRequest("Spring Boot", 3, 0.6));

        assertEquals(expected, actual);
        verify(mapper).searchSimilar(anyString(), eq(7L), eq(3), eq(0.6));
    }

    @Test
    void rejectsBlankQuery() {
        PgVectorKnowledgeRetriever service = new PgVectorKnowledgeRetriever(
                mock(EmbeddingService.class), mock(KnowledgeDocumentChunkMapper.class));
        assertThrows(IllegalArgumentException.class,
                () -> service.search(7L,
                        new KnowledgeSearchRequest("  ", 3, null)));
    }

    @Test
    void defaultsTopKToThree() {
        EmbeddingModel model = mock(EmbeddingModel.class);
        when(model.embed(anyString())).thenReturn(new float[1024]);
        KnowledgeDocumentChunkMapper mapper = mock(KnowledgeDocumentChunkMapper.class);
        when(mapper.searchSimilar(anyString(), eq(7L), anyInt(), anyDouble()))
                .thenReturn(List.of());
        PgVectorKnowledgeRetriever service = new PgVectorKnowledgeRetriever(new SpringAiEmbeddingService(model), mapper);

        service.search(7L, new KnowledgeSearchRequest("query", null, null));

        verify(mapper).searchSimilar(anyString(), eq(7L), eq(3), eq(0.55));
    }
}

