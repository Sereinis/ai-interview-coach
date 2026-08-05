package com.realproject.aicoach.ai.interview.dto;

import com.realproject.aicoach.rag.dto.KnowledgeSearchResult;

import java.util.List;

public record InterviewFollowUpResponse(
        String question,
        String targetPoint,
        String reason,
        String referenceAnswer,
        List<KnowledgeSearchResult> sources
) {
}
