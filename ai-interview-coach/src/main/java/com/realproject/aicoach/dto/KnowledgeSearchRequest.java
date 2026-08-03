package com.realproject.aicoach.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record KnowledgeSearchRequest(
        @NotBlank(message = "query must not be blank")
        String query,
        @Min(value = 1, message = "topK must be at least 1")
        @Max(value = 10, message = "topK must not exceed 10")
        Integer topK
) {
    public int effectiveTopK() {
        return topK == null ? 3 : topK;
    }
}
