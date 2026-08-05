package com.realproject.aicoach.ai.interview.controller;

import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpResponse;
import com.realproject.aicoach.ai.interview.service.InterviewFollowUpService;
import com.realproject.aicoach.auth.security.AuthenticatedUser;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequestMapping("/api/interview/follow-ups")
public class InterviewFollowUpController {

    private final InterviewFollowUpService followUpService;

    public InterviewFollowUpController(InterviewFollowUpService followUpService) {
        this.followUpService = followUpService;
    }

    @PostMapping
    public InterviewFollowUpResponse generate(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody InterviewFollowUpRequest request) {
        return followUpService.generate(new InterviewFollowUpRequest(
                user.id(), request.previousQuestion(), request.previousAnswer(),
                request.topic(), request.missingPoints(), request.topK(),
                request.minScore()));
    }
}
