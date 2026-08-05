package com.realproject.aicoach.ai.interview.controller;

import com.realproject.aicoach.ai.interview.dto.InterviewSessionPageResponse;
import com.realproject.aicoach.ai.interview.dto.InterviewStatisticsResponse;
import com.realproject.aicoach.ai.interview.service.InterviewHistoryService;
import com.realproject.aicoach.auth.security.AuthenticatedUser;
import com.realproject.aicoach.common.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interview/sessions")
@Tag(name = "模拟面试", description = "模拟面试会话、回答评估、追问、历史和统计")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class InterviewHistoryController {

    private final InterviewHistoryService historyService;

    public InterviewHistoryController(InterviewHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    @Operation(summary = "分页查询面试历史")
    public InterviewSessionPageResponse findPage(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        return historyService.findPage(user.id(), page, pageSize, status);
    }

    @GetMapping("/statistics")
    @Operation(summary = "查询面试统计与薄弱点")
    public InterviewStatisticsResponse statistics(
            @AuthenticationPrincipal AuthenticatedUser user) {
        return historyService.statistics(user.id());
    }
}
