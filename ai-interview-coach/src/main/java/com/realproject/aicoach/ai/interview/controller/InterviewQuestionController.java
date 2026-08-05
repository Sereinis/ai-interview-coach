package com.realproject.aicoach.ai.interview.controller;

import com.realproject.aicoach.ai.interview.dto.InterviewQuestionRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewQuestionResponse;
import com.realproject.aicoach.ai.interview.service.InterviewQuestionService;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interview/questions")
@Slf4j
@Hidden
public class InterviewQuestionController {
    private final InterviewQuestionService interviewQuestionService;
    public InterviewQuestionController(InterviewQuestionService interviewQuestionService) {
        this.interviewQuestionService = interviewQuestionService;
    }
    @PostMapping
    public InterviewQuestionResponse generate(@Valid @RequestBody InterviewQuestionRequest interviewQuestionRequest) {
        log.info("请求: {}", interviewQuestionRequest);
        InterviewQuestionResponse interviewQuestionResponse = interviewQuestionService.generate(interviewQuestionRequest);
        log.info("响应: {}", interviewQuestionResponse);
        return interviewQuestionResponse;
    }
}
