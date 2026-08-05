package com.realproject.aicoach.ai.interview.service;

import com.realproject.aicoach.ai.interview.dto.InterviewSessionPageResponse;
import com.realproject.aicoach.ai.interview.dto.InterviewStatisticsResponse;

public interface InterviewHistoryService {

    InterviewSessionPageResponse findPage(int page, int pageSize, String status);

    InterviewStatisticsResponse statistics();
}
