package com.realproject.aicoach.ai.interview.dto;

import java.time.LocalDateTime;

public record InterviewSessionSummaryResponse(
        Long id,
        String topic,
        String difficulty,
        String status,
        Integer maxRounds,
        long answeredRounds,
        Double averageScore,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
