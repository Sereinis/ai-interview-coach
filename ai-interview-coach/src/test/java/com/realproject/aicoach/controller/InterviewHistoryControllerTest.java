package com.realproject.aicoach.controller;

import com.realproject.aicoach.ai.interview.controller.InterviewHistoryController;
import com.realproject.aicoach.ai.interview.dto.InterviewSessionPageResponse;
import com.realproject.aicoach.ai.interview.dto.InterviewSessionSummaryResponse;
import com.realproject.aicoach.ai.interview.dto.InterviewStatisticsResponse;
import com.realproject.aicoach.ai.interview.dto.InterviewWeakPointStat;
import com.realproject.aicoach.ai.interview.service.InterviewHistoryService;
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

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;

@WebMvcTest(InterviewHistoryController.class)
@Import(SecurityConfig.class)
class InterviewHistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InterviewHistoryService historyService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void returnsPagedInterviewHistory() throws Exception {
        InterviewSessionSummaryResponse summary = new InterviewSessionSummaryResponse(
                3L, "Java 集合", "MEDIUM", "COMPLETED", 3,
                2, 78.5, null, null);
        when(historyService.findPage(7L, 2, 5, "COMPLETED"))
                .thenReturn(new InterviewSessionPageResponse(
                        List.of(summary), 6, 2, 5, 2));

        mockMvc.perform(get("/api/interview/sessions")
                        .with(authentication(auth()))
                        .param("page", "2")
                        .param("pageSize", "5")
                        .param("status", "COMPLETED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(3))
                .andExpect(jsonPath("$.items[0].answeredRounds").value(2))
                .andExpect(jsonPath("$.items[0].averageScore").value(78.5))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void usesDefaultPagination() throws Exception {
        when(historyService.findPage(7L, 1, 10, null))
                .thenReturn(new InterviewSessionPageResponse(
                        List.of(), 0, 1, 10, 0));

        mockMvc.perform(get("/api/interview/sessions")
                        .with(authentication(auth())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.pageSize").value(10));
    }

    @Test
    void returnsInterviewStatistics() throws Exception {
        when(historyService.statistics(7L)).thenReturn(new InterviewStatisticsResponse(
                4, 3, 1, 8, 76.0, 78.0, 70.0, 80.0,
                List.of(new InterviewWeakPointStat("HashMap 树化条件", 3))));

        mockMvc.perform(get("/api/interview/sessions/statistics")
                        .with(authentication(auth())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completedSessions").value(3))
                .andExpect(jsonPath("$.weakPoints[0].point")
                        .value("HashMap 树化条件"))
                .andExpect(jsonPath("$.weakPoints[0].count").value(3));
    }

    private static UsernamePasswordAuthenticationToken auth() {
        return new UsernamePasswordAuthenticationToken(
                new AuthenticatedUser(7L, "serein", "USER"), null, List.of());
    }
}
