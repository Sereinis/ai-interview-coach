package com.realproject.aicoach.controller;

import com.realproject.aicoach.ai.interview.controller.InterviewSessionController;
import com.realproject.aicoach.ai.interview.dto.InterviewRoundResponse;
import com.realproject.aicoach.ai.interview.dto.InterviewSessionResponse;
import com.realproject.aicoach.ai.interview.service.InterviewSessionService;
import com.realproject.aicoach.auth.security.AuthenticatedUser;
import com.realproject.aicoach.auth.security.JwtService;
import com.realproject.aicoach.auth.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;

@WebMvcTest(InterviewSessionController.class)
@Import(SecurityConfig.class)
class InterviewSessionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InterviewSessionService sessionService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void createsInterviewSession() throws Exception {
        when(sessionService.create(eq(7L), any())).thenReturn(response("IN_PROGRESS", null));

        mockMvc.perform(post("/api/interview/sessions")
                        .with(authentication(auth()))
                        .contentType("application/json")
                        .content("""
                                {
                                  "topic":"Java 集合",
                                  "difficulty":"MEDIUM",
                                  "maxRounds":3
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.rounds[0].questionType").value("INITIAL"));
    }

    @Test
    void returnsSessionHistory() throws Exception {
        when(sessionService.findById(7L, 1L)).thenReturn(response("IN_PROGRESS", null));

        mockMvc.perform(get("/api/interview/sessions/1")
                        .with(authentication(auth())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.topic").value("Java 集合"))
                .andExpect(jsonPath("$.rounds").isArray());
    }

    @Test
    void submitsAnswer() throws Exception {
        when(sessionService.submitAnswer(eq(7L), eq(1L), any()))
                .thenReturn(response("IN_PROGRESS", "HashMap 使用数组保存数据。"));

        mockMvc.perform(post("/api/interview/sessions/1/answers")
                        .with(authentication(auth()))
                        .contentType("application/json")
                        .content("""
                                {"answer":"HashMap 使用数组保存数据。"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rounds[0].answer")
                        .value("HashMap 使用数组保存数据。"));
    }

    @Test
    void rejectsInvalidSessionRequest() throws Exception {
        mockMvc.perform(post("/api/interview/sessions")
                        .with(authentication(auth()))
                        .contentType("application/json")
                        .content("""
                                {"topic":" ","difficulty":"UNKNOWN","maxRounds":11}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    private static InterviewSessionResponse response(String status, String answer) {
        InterviewRoundResponse round = new InterviewRoundResponse(
                10L, 1, "INITIAL", "HashMap 的底层原理是什么？",
                null, "参考答案", answer,
                answer == null ? null : 70,
                answer == null ? null : 75,
                answer == null ? null : 65,
                answer == null ? null : 80,
                List.of(), List.of(), null, null, null);
        return new InterviewSessionResponse(
                1L, "Java 集合", "MEDIUM", status, 3,
                null, null, List.of(round));
    }

    private static UsernamePasswordAuthenticationToken auth() {
        return new UsernamePasswordAuthenticationToken(
                new AuthenticatedUser(7L, "serein", "USER"), null, List.of());
    }
}
