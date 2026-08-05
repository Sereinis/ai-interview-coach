package com.realproject.aicoach.ai.interview.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record InterviewFollowUpRequest(
        @Schema(hidden = true)
        Long userId,
        @NotBlank(message = "previousQuestion must not be blank")
        @Size(max = 2000, message = "previousQuestion must not exceed 2000 characters")
        String previousQuestion,
        @NotBlank(message = "previousAnswer must not be blank")
        @Size(max = 10000, message = "previousAnswer must not exceed 10000 characters")
        String previousAnswer,
        @NotBlank(message = "topic must not be blank")
        @Size(max = 200, message = "topic must not exceed 200 characters")
        String topic,
        @NotEmpty(message = "missingPoints must not be empty")
        @Size(max = 10, message = "missingPoints must not exceed 10 items")
        List<@NotBlank(message = "missingPoint must not be blank")
             @Size(max = 500, message = "missingPoint must not exceed 500 characters") String> missingPoints,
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
