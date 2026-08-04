package com.realproject.aicoach.rag.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

public record KnowledgeSearchRequest(
        @NotBlank(message = "query must not be blank")
        String query,
        @Min(value = 1, message = "topK must be at least 1")
        @Max(value = 10, message = "topK must not exceed 10")
        Integer topK,
        @DecimalMin(value = "0.0", message = "minScore must be at least 0")
        @DecimalMax(value = "1.0", message = "minScore must not exceed 1")
        Double minScore
) {
    public int effectiveTopK() {
        return topK == null ? 3 : topK;
    }

    public double effectiveMinScore() {
        return minScore == null ? 0.55 : minScore;
    }
}
