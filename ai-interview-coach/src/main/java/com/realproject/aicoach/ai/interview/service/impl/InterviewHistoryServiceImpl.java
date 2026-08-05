package com.realproject.aicoach.ai.interview.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.realproject.aicoach.ai.interview.dto.InterviewSessionPageResponse;
import com.realproject.aicoach.ai.interview.dto.InterviewSessionSummaryResponse;
import com.realproject.aicoach.ai.interview.dto.InterviewStatisticsResponse;
import com.realproject.aicoach.ai.interview.dto.InterviewWeakPointStat;
import com.realproject.aicoach.ai.interview.exception.InterviewErrorCode;
import com.realproject.aicoach.ai.interview.exception.InterviewException;
import com.realproject.aicoach.ai.interview.mapper.InterviewRoundMapper;
import com.realproject.aicoach.ai.interview.mapper.InterviewSessionMapper;
import com.realproject.aicoach.ai.interview.query.InterviewSessionSummaryRow;
import com.realproject.aicoach.ai.interview.query.InterviewStatisticsRow;
import com.realproject.aicoach.ai.interview.service.InterviewHistoryService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class InterviewHistoryServiceImpl implements InterviewHistoryService {

    private static final Set<String> SUPPORTED_STATUSES = Set.of("IN_PROGRESS", "COMPLETED");
    private static final int MAX_PAGE_SIZE = 50;
    private static final int WEAK_POINT_LIMIT = 10;

    private final InterviewSessionMapper sessionMapper;
    private final InterviewRoundMapper roundMapper;
    private final ObjectMapper objectMapper;

    public InterviewHistoryServiceImpl(InterviewSessionMapper sessionMapper,
                                       InterviewRoundMapper roundMapper,
                                       ObjectMapper objectMapper) {
        this.sessionMapper = sessionMapper;
        this.roundMapper = roundMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public InterviewSessionPageResponse findPage(
            Long userId, int page, int pageSize, String status) {
        validatePage(page, pageSize);
        String normalizedStatus = normalizeStatus(status);
        int offset = (page - 1) * pageSize;

        List<InterviewSessionSummaryResponse> items = sessionMapper
                .findPage(userId, normalizedStatus, pageSize, offset)
                .stream()
                .map(this::toSummaryResponse)
                .toList();
        long total = sessionMapper.count(userId, normalizedStatus);
        int totalPages = total == 0 ? 0 : (int) ((total + pageSize - 1) / pageSize);
        return new InterviewSessionPageResponse(items, total, page, pageSize, totalPages);
    }

    @Override
    public InterviewStatisticsResponse statistics(Long userId) {
        InterviewStatisticsRow aggregate = sessionMapper.aggregateStatistics(userId);
        List<InterviewWeakPointStat> weakPoints = collectWeakPoints(
                roundMapper.findMissingPointsJson(userId));
        return new InterviewStatisticsResponse(
                valueOrZero(aggregate.getTotalSessions()),
                valueOrZero(aggregate.getCompletedSessions()),
                valueOrZero(aggregate.getInProgressSessions()),
                valueOrZero(aggregate.getAnsweredRounds()),
                aggregate.getAverageTotalScore(),
                aggregate.getAverageAccuracyScore(),
                aggregate.getAverageCompletenessScore(),
                aggregate.getAverageClarityScore(),
                weakPoints);
    }

    private List<InterviewWeakPointStat> collectWeakPoints(List<String> jsonValues) {
        return jsonValues.stream()
                .flatMap(json -> readPoints(json).stream())
                .map(String::trim)
                .filter(point -> !point.isEmpty())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(WEAK_POINT_LIMIT)
                .map(entry -> new InterviewWeakPointStat(entry.getKey(), entry.getValue()))
                .toList();
    }

    private List<String> readPoints(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() { });
        } catch (JsonProcessingException exception) {
            throw new InterviewException(InterviewErrorCode.INTERVIEW_STATISTICS_FAILED,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to parse interview weak-point statistics", exception);
        }
    }

    private InterviewSessionSummaryResponse toSummaryResponse(InterviewSessionSummaryRow row) {
        return new InterviewSessionSummaryResponse(
                row.getId(), row.getTopic(), row.getDifficulty(), row.getStatus(),
                row.getMaxRounds(), valueOrZero(row.getAnsweredRounds()),
                row.getAverageScore(), row.getCreatedAt(), row.getUpdatedAt());
    }

    private void validatePage(int page, int pageSize) {
        if (page < 1) {
            throw new IllegalArgumentException("page must be greater than or equal to 1");
        }
        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("pageSize must be between 1 and 50");
        }
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        String normalized = status.trim().toUpperCase();
        if (!SUPPORTED_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException(
                    "status must be IN_PROGRESS or COMPLETED");
        }
        return normalized;
    }

    private long valueOrZero(Long value) {
        return value == null ? 0 : value;
    }
}
