package com.realproject.aicoach.ai.interview.query;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InterviewSessionSummaryRow {
    private Long id;
    private String topic;
    private String difficulty;
    private String status;
    private Integer maxRounds;
    private Long answeredRounds;
    private Double averageScore;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
