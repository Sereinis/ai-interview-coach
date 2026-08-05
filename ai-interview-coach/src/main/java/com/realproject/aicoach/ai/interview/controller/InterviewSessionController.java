package com.realproject.aicoach.ai.interview.controller;

import com.realproject.aicoach.ai.interview.dto.CreateInterviewSessionRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewSessionResponse;
import com.realproject.aicoach.ai.interview.dto.SubmitInterviewAnswerRequest;
import com.realproject.aicoach.ai.interview.service.InterviewSessionService;
import com.realproject.aicoach.auth.security.AuthenticatedUser;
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
    public InterviewSessionResponse create(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody CreateInterviewSessionRequest request) {
        return sessionService.create(user.id(), request);
    }

    @GetMapping("/{sessionId}")
    public InterviewSessionResponse findById(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long sessionId) {
        return sessionService.findById(user.id(), sessionId);
    }

    @PostMapping("/{sessionId}/answers")
    public InterviewSessionResponse submitAnswer(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long sessionId,
            @Valid @RequestBody SubmitInterviewAnswerRequest request) {
        return sessionService.submitAnswer(user.id(), sessionId, request);
    }

    @PostMapping("/{sessionId}/complete")
    public InterviewSessionResponse complete(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long sessionId) {
        return sessionService.complete(user.id(), sessionId);
    }
}
