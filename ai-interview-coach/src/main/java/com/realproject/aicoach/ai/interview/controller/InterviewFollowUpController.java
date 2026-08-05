package com.realproject.aicoach.ai.interview.controller;

import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpResponse;
import com.realproject.aicoach.ai.interview.service.InterviewFollowUpService;
import com.realproject.aicoach.auth.security.AuthenticatedUser;
import com.realproject.aicoach.common.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequestMapping("/api/interview/follow-ups")
@Tag(name = "模拟面试", description = "模拟面试会话、回答评估、追问、历史和统计")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class InterviewFollowUpController {

    private final InterviewFollowUpService followUpService;

    public InterviewFollowUpController(InterviewFollowUpService followUpService) {
        this.followUpService = followUpService;
    }

    @PostMapping
    @Operation(summary = "独立生成追问", description = "根据上一轮回答的缺失点生成针对性追问")
    public InterviewFollowUpResponse generate(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody InterviewFollowUpRequest request) {
        return followUpService.generate(new InterviewFollowUpRequest(
                user.id(), request.previousQuestion(), request.previousAnswer(),
                request.topic(), request.missingPoints(), request.topK(),
                request.minScore()));
    }
}
