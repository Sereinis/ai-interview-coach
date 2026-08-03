package com.realproject.aicoach.service;

import com.realproject.aicoach.dto.KnowledgeSearchRequest;
import com.realproject.aicoach.dto.KnowledgeSearchResult;
import com.realproject.aicoach.mapper.KnowledgeDocumentChunkMapper;
import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class KnowledgeSearchServiceTest {

    @Test
    void embedsQueryAndSearchesTopK() {
        EmbeddingModel model = mock(EmbeddingModel.class);
        when(model.embed(anyString())).thenReturn(new float[1024]);
        KnowledgeDocumentChunkMapper mapper = mock(KnowledgeDocumentChunkMapper.class);
        List<KnowledgeSearchResult> expected = List.of(
                new KnowledgeSearchResult(1L, 2L, 0, "Spring Boot", 2, 0.92, null));
        when(mapper.searchSimilar(anyString(), eq(3))).thenReturn(expected);

        KnowledgeSearchService service = new KnowledgeSearchService(new EmbeddingService(model), mapper);
        List<KnowledgeSearchResult> actual = service.search(new KnowledgeSearchRequest("Spring Boot", 3));

        assertEquals(expected, actual);
        verify(mapper).searchSimilar(anyString(), eq(3));
    }

    @Test
    void rejectsBlankQuery() {
        KnowledgeSearchService service = new KnowledgeSearchService(
                mock(EmbeddingService.class), mock(KnowledgeDocumentChunkMapper.class));
        assertThrows(IllegalArgumentException.class,
                () -> service.search(new KnowledgeSearchRequest("  ", 3)));
    }

    @Test
    void defaultsTopKToThree() {
        EmbeddingModel model = mock(EmbeddingModel.class);
        when(model.embed(anyString())).thenReturn(new float[1024]);
        KnowledgeDocumentChunkMapper mapper = mock(KnowledgeDocumentChunkMapper.class);
        when(mapper.searchSimilar(anyString(), anyInt())).thenReturn(List.of());
        KnowledgeSearchService service = new KnowledgeSearchService(new EmbeddingService(model), mapper);

        service.search(new KnowledgeSearchRequest("query", null));

        verify(mapper).searchSimilar(anyString(), eq(3));
    }
}
