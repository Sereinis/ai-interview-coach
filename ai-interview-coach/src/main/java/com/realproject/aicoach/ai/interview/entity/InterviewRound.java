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
public class InterviewRound {
    private Long id;
    private Long sessionId;
    private Long userId;
    private Integer roundNumber;
    private String questionType;
    private String question;
    private String targetPoint;
    private String referenceAnswer;
    private String answer;
    private Integer totalScore;
    private Integer accuracyScore;
    private Integer completenessScore;
    private Integer clarityScore;
    private String strengthsJson;
    private String missingPointsJson;
    private String improvementAdvice;
    private LocalDateTime answeredAt;
    private LocalDateTime createdAt;
}
