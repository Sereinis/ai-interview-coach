package com.realproject.aicoach.ai.interview.dto;

import java.util.List;

public record InterviewSessionPageResponse(
        List<InterviewSessionSummaryResponse> items,
        long total,
        int page,
        int pageSize,
        int totalPages
) {
}
