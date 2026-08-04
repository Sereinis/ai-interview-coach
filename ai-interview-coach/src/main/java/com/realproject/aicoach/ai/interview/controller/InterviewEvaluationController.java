package com.realproject.aicoach.ai.interview.controller;

import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationResponse;
import com.realproject.aicoach.ai.interview.service.InterviewEvaluationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interview/evaluations")
public class InterviewEvaluationController {

    private final InterviewEvaluationService evaluationService;

    public InterviewEvaluationController(InterviewEvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @PostMapping
    public InterviewEvaluationResponse evaluate(
            @Valid @RequestBody InterviewEvaluationRequest request) {
        return evaluationService.evaluate(request);
    }
}
