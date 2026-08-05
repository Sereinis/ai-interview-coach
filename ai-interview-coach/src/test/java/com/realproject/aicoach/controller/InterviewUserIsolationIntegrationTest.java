package com.realproject.aicoach.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.realproject.aicoach.ai.interview.dto.InterviewQuestionResponse;
import com.realproject.aicoach.ai.interview.service.InterviewEvaluationService;
import com.realproject.aicoach.ai.interview.service.InterviewFollowUpService;
import com.realproject.aicoach.ai.interview.service.InterviewQuestionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DirtiesContext
class InterviewUserIsolationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private InterviewQuestionService questionService;

    @MockitoBean
    private InterviewEvaluationService evaluationService;

    @MockitoBean
    private InterviewFollowUpService followUpService;

    @Test
    void isolatesInterviewSessionsBetweenUsers() throws Exception {
        when(questionService.generate(any())).thenReturn(
                new InterviewQuestionResponse(
                        "HashMap 的底层原理是什么？",
                        "基于数组、链表和红黑树。",
                        List.of("数组", "链表", "红黑树")));
        String suffix = Long.toString(Math.abs(System.nanoTime() % 1_000_000L));
        String tokenA = registerAndLogin("usera_" + suffix);
        String tokenB = registerAndLogin("userb_" + suffix);

        long sessionA = createSession(tokenA, "Java 集合");
        long sessionB = createSession(tokenB, "Spring Boot");

        mockMvc.perform(get("/api/interview/sessions")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].id").value(sessionA))
                .andExpect(jsonPath("$.items[0].topic").value("Java 集合"));

        mockMvc.perform(get("/api/interview/sessions")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenB)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].id").value(sessionB))
                .andExpect(jsonPath("$.items[0].topic").value("Spring Boot"));

        mockMvc.perform(get("/api/interview/sessions/{id}", sessionB)
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenA)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code")
                        .value("INTERVIEW_SESSION_NOT_FOUND"));

        mockMvc.perform(get("/api/interview/sessions/statistics")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSessions").value(1));
    }

    @Test
    void rejectsInterviewRequestWithoutToken() throws Exception {
        mockMvc.perform(get("/api/interview/sessions"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code")
                        .value("AUTHENTICATION_REQUIRED"));
    }

    private String registerAndLogin(String username) throws Exception {
        String email = username + "@example.com";
        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("""
                                {
                                  "username":"%s",
                                  "email":"%s",
                                  "password":"password123"
                                }
                                """.formatted(username, email)))
                .andExpect(status().isCreated());

        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("""
                                {"username":"%s","password":"password123"}
                                """.formatted(username)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("accessToken").asText();
    }

    private long createSession(String token, String topic) throws Exception {
        String body = mockMvc.perform(post("/api/interview/sessions")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType("application/json")
                        .content("""
                                {"topic":"%s","difficulty":"MEDIUM","maxRounds":3}
                                """.formatted(topic)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode response = objectMapper.readTree(body);
        return response.get("id").asLong();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
