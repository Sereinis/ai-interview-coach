package com.realproject.aicoach.ai.interview.service;

import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationResponse;

public interface InterviewEvaluationService {

    InterviewEvaluationResponse evaluate(InterviewEvaluationRequest request);
}
