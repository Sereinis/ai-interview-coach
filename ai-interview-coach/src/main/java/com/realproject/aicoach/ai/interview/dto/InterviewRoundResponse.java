package com.realproject.aicoach.ai.interview.dto;

import java.time.LocalDateTime;
import java.util.List;
//每轮对话的内容
public record InterviewRoundResponse(
        Long id,
        Integer roundNumber,
        String questionType,
        String question,
        String targetPoint,
        String referenceAnswer,
        String answer,
        Integer totalScore,
        Integer accuracyScore,
        Integer completenessScore,
        Integer clarityScore,
        List<String> strengths,
        List<String> missingPoints,
        String improvementAdvice,
        LocalDateTime answeredAt,
        LocalDateTime createdAt
) {
}

