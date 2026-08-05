package com.realproject.aicoach.ai.interview.dto;

import java.util.List;

public record InterviewStatisticsResponse(
        long totalSessions,
        long completedSessions,
        long inProgressSessions,
        long answeredRounds,
        Double averageTotalScore,
        Double averageAccuracyScore,
        Double averageCompletenessScore,
        Double averageClarityScore,
        List<InterviewWeakPointStat> weakPoints
) {
}
