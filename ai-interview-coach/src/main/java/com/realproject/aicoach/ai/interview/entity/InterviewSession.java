package com.realproject.aicoach.ai.interview.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewSession {
    private Long id;
    private Long userId;
    private String topic;
    private String difficulty;
    private String status;
    private Integer maxRounds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
