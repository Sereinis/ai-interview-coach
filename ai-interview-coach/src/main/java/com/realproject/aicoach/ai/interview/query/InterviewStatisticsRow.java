package com.realproject.aicoach.ai.interview.query;

import lombok.Data;

@Data
public class InterviewStatisticsRow {
    private Long totalSessions;
    private Long completedSessions;
    private Long inProgressSessions;
    private Long answeredRounds;
    private Double averageTotalScore;
    private Double averageAccuracyScore;
    private Double averageCompletenessScore;
    private Double averageClarityScore;
}
