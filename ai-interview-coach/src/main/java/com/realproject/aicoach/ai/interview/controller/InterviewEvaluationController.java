package com.realproject.aicoach.ai.interview.controller;

import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationResponse;
import com.realproject.aicoach.ai.interview.service.InterviewEvaluationService;
import com.realproject.aicoach.auth.security.AuthenticatedUser;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequestMapping("/api/interview/evaluations")
public class InterviewEvaluationController {

    private final InterviewEvaluationService evaluationService;

    public InterviewEvaluationController(InterviewEvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @PostMapping
    public InterviewEvaluationResponse evaluate(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody InterviewEvaluationRequest request) {
        return evaluationService.evaluate(new InterviewEvaluationRequest(
                user.id(), request.question(), request.answer(), request.topic(),
                request.topK(), request.minScore()));
    }
}
