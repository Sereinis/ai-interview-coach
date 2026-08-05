package com.realproject.aicoach.controller;

import com.realproject.aicoach.ai.interview.controller.InterviewEvaluationController;
import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationResponse;
import com.realproject.aicoach.ai.interview.service.InterviewEvaluationService;
import com.realproject.aicoach.auth.config.SecurityConfig;
import com.realproject.aicoach.auth.security.AuthenticatedUser;
import com.realproject.aicoach.auth.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InterviewEvaluationController.class)
@Import(SecurityConfig.class)
class InterviewEvaluationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InterviewEvaluationService evaluationService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void returnsStructuredEvaluation() throws Exception {
        when(evaluationService.evaluate(any())).thenReturn(
                new InterviewEvaluationResponse(
                        78, 80, 70, 85,
                        List.of("说明了数组结构"),
                        List.of("没有说明红黑树"),
                        "补充树化条件。",
                        "HashMap 由数组、链表和红黑树组成。",
                        List.of()));

        mockMvc.perform(post("/api/interview/evaluations")
                        .with(authentication(auth()))
                        .contentType("application/json")
                        .content("""
                                {
                                  "question":"HashMap 的底层原理是什么？",
                                  "answer":"HashMap 使用数组保存数据。",
                                  "topic":"Java 集合"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalScore").value(78))
                .andExpect(jsonPath("$.accuracyScore").value(80))
                .andExpect(jsonPath("$.strengths[0]").value("说明了数组结构"))
                .andExpect(jsonPath("$.sources").isArray());
    }

    @Test
    void rejectsBlankAnswer() throws Exception {
        mockMvc.perform(post("/api/interview/evaluations")
                        .with(authentication(auth()))
                        .contentType("application/json")
                        .content("""
                                {
                                  "question":"HashMap 的底层原理是什么？",
                                  "answer":" ",
                                  "topic":"Java 集合"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fieldErrors.answer").value("answer must not be blank"));
    }

    private static UsernamePasswordAuthenticationToken auth() {
        return new UsernamePasswordAuthenticationToken(
                new AuthenticatedUser(7L, "serein", "USER"), null, List.of());
    }
}
