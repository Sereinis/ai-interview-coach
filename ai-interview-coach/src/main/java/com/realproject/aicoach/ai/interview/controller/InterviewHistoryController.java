package com.realproject.aicoach.ai.interview.controller;

import com.realproject.aicoach.ai.interview.dto.InterviewSessionPageResponse;
import com.realproject.aicoach.ai.interview.dto.InterviewStatisticsResponse;
import com.realproject.aicoach.ai.interview.service.InterviewHistoryService;
import com.realproject.aicoach.auth.security.AuthenticatedUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interview/sessions")
public class InterviewHistoryController {

    private final InterviewHistoryService historyService;

    public InterviewHistoryController(InterviewHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public InterviewSessionPageResponse findPage(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        return historyService.findPage(user.id(), page, pageSize, status);
    }

    @GetMapping("/statistics")
    public InterviewStatisticsResponse statistics(
            @AuthenticationPrincipal AuthenticatedUser user) {
        return historyService.statistics(user.id());
    }
}
