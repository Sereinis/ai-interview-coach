package com.realproject.aicoach.ai.interview.service;

import com.realproject.aicoach.ai.interview.dto.InterviewQuestionRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewQuestionResponse;

public interface InterviewQuestionService {
    InterviewQuestionResponse generate(InterviewQuestionRequest request);
}
