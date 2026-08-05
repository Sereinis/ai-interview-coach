package com.realproject.aicoach.controller;

import com.realproject.aicoach.auth.config.SecurityConfig;
import com.realproject.aicoach.auth.security.AuthenticatedUser;
import com.realproject.aicoach.auth.security.JwtService;
import com.realproject.aicoach.rag.controller.RagChatController;
import com.realproject.aicoach.rag.dto.RagChatResponse;
import com.realproject.aicoach.rag.service.RagChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RagChatController.class)
@Import(SecurityConfig.class)
class RagChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RagChatService ragChatService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void returnsRagAnswer() throws Exception {
        when(ragChatService.chat(eq(7L), any()))
                .thenReturn(new RagChatResponse("知识库回答", List.of()));

        mockMvc.perform(post("/api/rag/chat")
                        .with(authentication(auth()))
                        .contentType("application/json")
                        .content("""
                                {"question":"什么是 Spring Boot？","topK":3,"minScore":0.55}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("知识库回答"))
                .andExpect(jsonPath("$.sources").isArray());
    }

    @Test
    void rejectsInvalidRequest() throws Exception {
        mockMvc.perform(post("/api/rag/chat")
                        .with(authentication(auth()))
                        .contentType("application/json")
                        .content("""
                                {"question":" ","topK":11}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    private static UsernamePasswordAuthenticationToken auth() {
        return new UsernamePasswordAuthenticationToken(
                new AuthenticatedUser(7L, "serein", "USER"), null, List.of());
    }
}
