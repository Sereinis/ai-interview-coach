package com.realproject.aicoach.ai.interview.controller;

import com.realproject.aicoach.ai.interview.dto.CreateInterviewSessionRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewSessionResponse;
import com.realproject.aicoach.ai.interview.dto.SubmitInterviewAnswerRequest;
import com.realproject.aicoach.ai.interview.service.InterviewSessionService;
import com.realproject.aicoach.auth.security.AuthenticatedUser;
import com.realproject.aicoach.common.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interview/sessions")
@Tag(name = "模拟面试", description = "模拟面试会话、回答评估、追问、历史和统计")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class InterviewSessionController {

    private final InterviewSessionService sessionService;

    public InterviewSessionController(InterviewSessionService sessionService) {
        this.sessionService = sessionService;
    }

    /*
    * 创建一次面试
    * @Param CreateInterviewSessionRequest
    * @return InterviewSessionResponse*/
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "创建模拟面试会话")
    public InterviewSessionResponse create(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody CreateInterviewSessionRequest request) {
        return sessionService.create(user.id(), request);
    }

    @GetMapping("/{sessionId}")
    @Operation(summary = "查询面试会话详情")
    public InterviewSessionResponse findById(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long sessionId) {
        return sessionService.findById(user.id(), sessionId);
    }

    @PostMapping("/{sessionId}/answers")
    @Operation(summary = "提交本轮回答", description = "完成评分，并在需要时生成下一轮追问")
    public InterviewSessionResponse submitAnswer(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long sessionId,
            @Valid @RequestBody SubmitInterviewAnswerRequest request) {
        return sessionService.submitAnswer(user.id(), sessionId, request);
    }

    @PostMapping("/{sessionId}/complete")
    @Operation(summary = "提前结束面试会话")
    public InterviewSessionResponse complete(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long sessionId) {
        return sessionService.complete(user.id(), sessionId);
    }
}
