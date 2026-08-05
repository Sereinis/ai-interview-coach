package com.realproject.aicoach.ai.interview.controller;

import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationResponse;
import com.realproject.aicoach.ai.interview.service.InterviewEvaluationService;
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
@RequestMapping("/api/interview/evaluations")
@Tag(name = "模拟面试", description = "模拟面试会话、回答评估、追问、历史和统计")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class InterviewEvaluationController {

    private final InterviewEvaluationService evaluationService;

    public InterviewEvaluationController(InterviewEvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @PostMapping
    @Operation(summary = "独立评估面试回答", description = "结合当前用户知识库生成结构化评分")
    public InterviewEvaluationResponse evaluate(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody InterviewEvaluationRequest request) {
        return evaluationService.evaluate(new InterviewEvaluationRequest(
                user.id(), request.question(), request.answer(), request.topic(),
                request.topK(), request.minScore()));
    }
}
