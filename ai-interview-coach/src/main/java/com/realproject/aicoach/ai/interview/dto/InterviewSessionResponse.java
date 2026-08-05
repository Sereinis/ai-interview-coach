package com.realproject.aicoach.ai.interview.dto;

import java.time.LocalDateTime;
import java.util.List;
//一轮完整面试
public record InterviewSessionResponse(
        Long id,
        String topic,
        String difficulty,
        String status,
        Integer maxRounds,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<InterviewRoundResponse> rounds
) {
}

