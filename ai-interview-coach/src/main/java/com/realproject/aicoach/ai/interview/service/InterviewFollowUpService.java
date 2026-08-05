package com.realproject.aicoach.ai.interview.service;

import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpResponse;

public interface InterviewFollowUpService {

    InterviewFollowUpResponse generate(InterviewFollowUpRequest request);
}
