package com.realproject.aicoach.service;

import com.realproject.aicoach.rag.dto.KnowledgeSearchRequest;
import com.realproject.aicoach.rag.dto.KnowledgeSearchResult;
import com.realproject.aicoach.rag.dto.RagChatRequest;
import com.realproject.aicoach.rag.dto.RagChatResponse;
import com.realproject.aicoach.rag.dto.RagStreamEvent;
import com.realproject.aicoach.rag.exception.RagErrorCode;
import com.realproject.aicoach.rag.exception.RagException;
import com.realproject.aicoach.rag.retriever.KnowledgeRetriever;
import com.realproject.aicoach.rag.service.RagChatService;
import com.realproject.aicoach.ai.chat.ChatService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class RagChatServiceTest {

    private static KnowledgeSearchResult source() {
        return new KnowledgeSearchResult(1L, 2L, "测试文档", 0,
                "Spring Boot 可以简化 Spring 应用的配置。", 12, 0.91, null);
    }

    @Test
    void retrievesContextAndAsksModelToAnswer() {
        KnowledgeRetriever searchService = mock(KnowledgeRetriever.class);
        ChatService chatService = mock(ChatService.class);
        when(searchService.search(eq(7L), any(KnowledgeSearchRequest.class))).thenReturn(List.of(source()));
        when(chatService.chat(anyString(), anyString())).thenReturn("它可以简化配置。[资料1]");

        RagChatResponse response = new RagChatService(searchService, chatService)
                .chat(7L, new RagChatRequest("Spring Boot 有什么作用？", 3, 0.55));

        assertEquals("它可以简化配置。[资料1]", response.answer());
        assertEquals(List.of(source()), response.sources());
        verify(chatService).chat(anyString(), anyString());
    }

    @Test
    void doesNotCallModelWhenKnowledgeBaseIsEmpty() {
        KnowledgeRetriever searchService = mock(KnowledgeRetriever.class);
        ChatService chatService = mock(ChatService.class);
        when(searchService.search(eq(7L), any(KnowledgeSearchRequest.class))).thenReturn(List.of());

        RagChatResponse response = new RagChatService(searchService, chatService)
                .chat(7L, new RagChatRequest("问题", null, null));

        assertTrue(response.sources().isEmpty());
        verifyNoInteractions(chatService);
    }

    @Test
    void streamsRetrievedAnswer() {
        KnowledgeRetriever searchService = mock(KnowledgeRetriever.class);
        ChatService chatService = mock(ChatService.class);
        when(searchService.search(eq(7L), any(KnowledgeSearchRequest.class))).thenReturn(List.of(source()));
        when(chatService.streamChat(anyString(), anyString()))
                .thenReturn(reactor.core.publisher.Flux.just("库存", "预占18分钟"));

        assertEquals(List.of("库存", "预占18分钟"),
                new RagChatService(searchService, chatService)
                        .streamChat(7L, new RagChatRequest("库存多久？", 3, 0.55))
                        .collectList().block());
    }

    @Test
    void convertsModelFailureToErrorAndDoneEvents() {
        KnowledgeRetriever searchService = mock(KnowledgeRetriever.class);
        ChatService chatService = mock(ChatService.class);
        when(searchService.search(eq(7L), any(KnowledgeSearchRequest.class))).thenReturn(List.of(source()));
        when(chatService.streamChat(anyString(), anyString()))
                .thenReturn(reactor.core.publisher.Flux.error(new RuntimeException("provider unavailable")));

        List<RagStreamEvent> events = new RagChatService(searchService, chatService)
                .streamChatEvents(7L, new RagChatRequest("问题", 3, 0.55))
                .collectList().block();

        assertEquals(List.of("sources", "error", "done"),
                events.stream().map(RagStreamEvent::type).toList());
    }

    @Test
    void convertsSearchFailureToErrorAndDoneEvents() {
        KnowledgeRetriever searchService = mock(KnowledgeRetriever.class);
        when(searchService.search(eq(7L), any(KnowledgeSearchRequest.class)))
                .thenThrow(new RuntimeException("database unavailable"));

        List<RagStreamEvent> events = new RagChatService(searchService, mock(ChatService.class))
                .streamChatEvents(7L, new RagChatRequest("问题", 3, 0.55))
                .collectList().block();

        assertEquals(List.of("error", "done"),
                events.stream().map(RagStreamEvent::type).toList());
    }

    @Test
    void wrapsModelFailureForNormalResponse() {
        KnowledgeRetriever searchService = mock(KnowledgeRetriever.class);
        ChatService chatService = mock(ChatService.class);
        when(searchService.search(eq(7L), any(KnowledgeSearchRequest.class))).thenReturn(List.of(source()));
        when(chatService.chat(anyString(), anyString())).thenThrow(new RuntimeException("provider down"));

        RagException exception = assertThrows(RagException.class,
                () -> new RagChatService(searchService, chatService)
                        .chat(7L, new RagChatRequest("问题", 3, 0.55)));
        assertEquals(RagErrorCode.RAG_MODEL_FAILED, exception.getCode());
    }
}
