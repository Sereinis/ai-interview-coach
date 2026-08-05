package com.realproject.aicoach.ai.interview.service;

import com.realproject.aicoach.ai.interview.dto.CreateInterviewSessionRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewSessionResponse;
import com.realproject.aicoach.ai.interview.dto.SubmitInterviewAnswerRequest;

public interface InterviewSessionService {

    InterviewSessionResponse create(CreateInterviewSessionRequest request);

    InterviewSessionResponse findById(Long sessionId);

    InterviewSessionResponse submitAnswer(Long sessionId, SubmitInterviewAnswerRequest request);

    InterviewSessionResponse complete(Long sessionId);
}

