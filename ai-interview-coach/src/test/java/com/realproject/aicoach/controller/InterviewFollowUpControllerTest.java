package com.realproject.aicoach.controller;

import com.realproject.aicoach.ai.interview.controller.InterviewFollowUpController;
import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpResponse;
import com.realproject.aicoach.ai.interview.service.InterviewFollowUpService;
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

@WebMvcTest(InterviewFollowUpController.class)
@Import(SecurityConfig.class)
class InterviewFollowUpControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InterviewFollowUpService followUpService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void returnsFollowUpQuestion() throws Exception {
        when(followUpService.generate(any())).thenReturn(
                new InterviewFollowUpResponse(
                        "HashMap 在什么条件下会把链表转换为红黑树？",
                        "红黑树转换条件",
                        "上一轮回答没有说明树化条件。",
                        "链表长度达到 8 且数组容量至少为 64 时会树化。",
                        List.of()));

        mockMvc.perform(post("/api/interview/follow-ups")
                        .with(authentication(auth()))
                        .contentType("application/json")
                        .content("""
                                {
                                  "previousQuestion":"HashMap 的底层原理是什么？",
                                  "previousAnswer":"HashMap 使用数组保存数据。",
                                  "topic":"Java 集合",
                                  "missingPoints":["没有说明红黑树转换条件"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.question").value(
                        "HashMap 在什么条件下会把链表转换为红黑树？"))
                .andExpect(jsonPath("$.targetPoint").value("红黑树转换条件"))
                .andExpect(jsonPath("$.sources").isArray());
    }

    @Test
    void rejectsEmptyMissingPoints() throws Exception {
        mockMvc.perform(post("/api/interview/follow-ups")
                        .with(authentication(auth()))
                        .contentType("application/json")
                        .content("""
                                {
                                  "previousQuestion":"HashMap 的底层原理是什么？",
                                  "previousAnswer":"HashMap 使用数组保存数据。",
                                  "topic":"Java 集合",
                                  "missingPoints":[]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fieldErrors.missingPoints")
                        .value("missingPoints must not be empty"));
    }

    private static UsernamePasswordAuthenticationToken auth() {
        return new UsernamePasswordAuthenticationToken(
                new AuthenticatedUser(7L, "serein", "USER"), null, List.of());
    }
}
