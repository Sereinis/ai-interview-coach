package com.realproject.aicoach.ai.interview.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
//创建一轮面试
public record CreateInterviewSessionRequest(
        @NotBlank(message = "topic must not be blank")
        @Size(max = 200, message = "topic must not exceed 200 characters")
        String topic,
        @NotBlank(message = "difficulty must not be blank")
        @Pattern(regexp = "^(EASY|MEDIUM|HARD)$",
                message = "difficulty must be EASY, MEDIUM or HARD")
        String difficulty,
        @Min(value = 1, message = "maxRounds must be at least 1")
        @Max(value = 10, message = "maxRounds must not exceed 10")
        Integer maxRounds
) {
    public int effectiveMaxRounds() {
        return maxRounds == null ? 5 : maxRounds;
    }
}

