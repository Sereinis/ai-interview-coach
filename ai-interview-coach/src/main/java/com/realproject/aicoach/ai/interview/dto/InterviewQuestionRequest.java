package com.realproject.aicoach.ai.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/*
* 负责接收用户输入
* 包含面试主题和难度等级
*/
public record InterviewQuestionRequest(
        @NotBlank(message = "topic must not be blank")
        String topic,
        @NotBlank(message = "difficulty must not be blank")
        @Pattern(
                regexp = "^(EASY|MEDIUM|HARD)$",
                message = "difficulty must be EASY, MEDIUM or HARD"
        )
        String difficulty
) {
}
