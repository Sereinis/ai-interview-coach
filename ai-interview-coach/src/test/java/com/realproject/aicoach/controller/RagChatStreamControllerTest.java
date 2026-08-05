package com.realproject.aicoach.controller;

import com.realproject.aicoach.rag.controller.RagChatController;
import com.realproject.aicoach.rag.dto.RagStreamEvent;
import com.realproject.aicoach.rag.service.RagChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import reactor.core.publisher.Flux;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RagChatController.class)
@AutoConfigureMockMvc(addFilters = false)
class RagChatStreamControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RagChatService ragChatService;

    @Test
    void streamsRagAnswer() throws Exception {
        when(ragChatService.streamChatEvents(any()))
                .thenReturn(Flux.just(
                        RagStreamEvent.sources(List.of()),
                        RagStreamEvent.content("星桥系统"),
                        RagStreamEvent.done()));

        mockMvc.perform(post("/api/rag/chat/stream")
                        .contentType("application/json")
                        .content("""
                                {"question":"库存预占多久？","topK":3,"minScore":0.55}
                                """))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/event-stream"));
    }
}
