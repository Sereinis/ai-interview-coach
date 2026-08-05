package com.realproject.aicoach.ai.interview.controller;

import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpResponse;
import com.realproject.aicoach.ai.interview.service.InterviewFollowUpService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interview/follow-ups")
public class InterviewFollowUpController {

    private final InterviewFollowUpService followUpService;

    public InterviewFollowUpController(InterviewFollowUpService followUpService) {
        this.followUpService = followUpService;
    }

    @PostMapping
    public InterviewFollowUpResponse generate(
            @Valid @RequestBody InterviewFollowUpRequest request) {
        return followUpService.generate(request);
    }
}
