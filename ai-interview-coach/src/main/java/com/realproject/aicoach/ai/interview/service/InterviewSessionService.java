package com.realproject.aicoach.ai.interview.service;

import com.realproject.aicoach.ai.interview.dto.CreateInterviewSessionRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewSessionResponse;
import com.realproject.aicoach.ai.interview.dto.SubmitInterviewAnswerRequest;

public interface InterviewSessionService {

    InterviewSessionResponse create(Long userId, CreateInterviewSessionRequest request);

    InterviewSessionResponse findById(Long userId, Long sessionId);

    InterviewSessionResponse submitAnswer(
            Long userId, Long sessionId, SubmitInterviewAnswerRequest request);

    InterviewSessionResponse complete(Long userId, Long sessionId);
}
