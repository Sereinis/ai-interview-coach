package com.realproject.aicoach.ai.interview.dto;

import com.realproject.aicoach.rag.dto.KnowledgeSearchResult;

import java.util.List;

public record InterviewEvaluationResponse(
        int totalScore,
        int accuracyScore,
        int completenessScore,
        int clarityScore,
        List<String> strengths,
        List<String> missingPoints,
        String improvementAdvice,
        String referenceAnswer,
        List<KnowledgeSearchResult> sources
) {
}
