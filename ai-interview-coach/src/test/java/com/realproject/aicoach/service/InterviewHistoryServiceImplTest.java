package com.realproject.aicoach.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.realproject.aicoach.ai.interview.dto.InterviewSessionPageResponse;
import com.realproject.aicoach.ai.interview.dto.InterviewStatisticsResponse;
import com.realproject.aicoach.ai.interview.exception.InterviewErrorCode;
import com.realproject.aicoach.ai.interview.exception.InterviewException;
import com.realproject.aicoach.ai.interview.mapper.InterviewRoundMapper;
import com.realproject.aicoach.ai.interview.mapper.InterviewSessionMapper;
import com.realproject.aicoach.ai.interview.query.InterviewSessionSummaryRow;
import com.realproject.aicoach.ai.interview.query.InterviewStatisticsRow;
import com.realproject.aicoach.ai.interview.service.impl.InterviewHistoryServiceImpl;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InterviewHistoryServiceImplTest {

    @Test
    void returnsPageAndNormalizesStatus() {
        InterviewSessionMapper sessionMapper = mock(InterviewSessionMapper.class);
        InterviewRoundMapper roundMapper = mock(InterviewRoundMapper.class);
        InterviewSessionSummaryRow row = new InterviewSessionSummaryRow();
        row.setId(5L);
        row.setTopic("Spring Boot");
        row.setStatus("COMPLETED");
        row.setMaxRounds(3);
        row.setAnsweredRounds(2L);
        row.setAverageScore(82.5);
        when(sessionMapper.findPage(7L, "COMPLETED", 5, 5))
                .thenReturn(List.of(row));
        when(sessionMapper.count(7L, "COMPLETED")).thenReturn(6L);

        InterviewSessionPageResponse response = service(sessionMapper, roundMapper)
                .findPage(7L, 2, 5, " completed ");

        assertEquals(6, response.total());
        assertEquals(2, response.totalPages());
        assertEquals(82.5, response.items().getFirst().averageScore());
        verify(sessionMapper).findPage(7L, "COMPLETED", 5, 5);
    }

    @Test
    void rejectsInvalidPageParametersAndStatus() {
        InterviewHistoryServiceImpl service = service(
                mock(InterviewSessionMapper.class), mock(InterviewRoundMapper.class));

        assertThrows(IllegalArgumentException.class,
                () -> service.findPage(7L, 0, 10, null));
        assertThrows(IllegalArgumentException.class,
                () -> service.findPage(7L, 1, 51, null));
        assertThrows(IllegalArgumentException.class,
                () -> service.findPage(7L, 1, 10, "PAUSED"));
    }

    @Test
    void aggregatesScoresAndWeakPoints() {
        InterviewSessionMapper sessionMapper = mock(InterviewSessionMapper.class);
        InterviewRoundMapper roundMapper = mock(InterviewRoundMapper.class);
        InterviewStatisticsRow row = statisticsRow();
        when(sessionMapper.aggregateStatistics(7L)).thenReturn(row);
        when(roundMapper.findMissingPointsJson(7L)).thenReturn(List.of(
                "[\"HashMap 树化条件\",\"线程安全\"]",
                "[\" HashMap 树化条件 \",\"GC Roots\"]",
                "[\"线程安全\"]"));

        InterviewStatisticsResponse response = service(sessionMapper, roundMapper)
                .statistics(7L);

        assertEquals(4, response.totalSessions());
        assertEquals(76.5, response.averageTotalScore());
        assertEquals("HashMap 树化条件", response.weakPoints().get(0).point());
        assertEquals(2, response.weakPoints().get(0).count());
        assertEquals("线程安全", response.weakPoints().get(1).point());
        assertEquals(2, response.weakPoints().get(1).count());
    }

    @Test
    void limitsWeakPointsToTopTen() {
        InterviewSessionMapper sessionMapper = mock(InterviewSessionMapper.class);
        InterviewRoundMapper roundMapper = mock(InterviewRoundMapper.class);
        when(sessionMapper.aggregateStatistics(7L)).thenReturn(statisticsRow());
        List<String> values = new ArrayList<>();
        for (int index = 0; index < 12; index++) {
            values.add("[\"point-" + index + "\"]");
        }
        when(roundMapper.findMissingPointsJson(7L)).thenReturn(values);

        InterviewStatisticsResponse response = service(sessionMapper, roundMapper)
                .statistics(7L);

        assertEquals(10, response.weakPoints().size());
    }

    @Test
    void reportsCorruptedWeakPointJson() {
        InterviewSessionMapper sessionMapper = mock(InterviewSessionMapper.class);
        InterviewRoundMapper roundMapper = mock(InterviewRoundMapper.class);
        when(sessionMapper.aggregateStatistics(7L)).thenReturn(statisticsRow());
        when(roundMapper.findMissingPointsJson(7L)).thenReturn(List.of("not-json"));

        InterviewException exception = assertThrows(InterviewException.class,
                () -> service(sessionMapper, roundMapper).statistics(7L));

        assertEquals(InterviewErrorCode.INTERVIEW_STATISTICS_FAILED,
                exception.getCode());
    }

    private static InterviewHistoryServiceImpl service(
            InterviewSessionMapper sessionMapper,
            InterviewRoundMapper roundMapper) {
        return new InterviewHistoryServiceImpl(
                sessionMapper, roundMapper, new ObjectMapper());
    }

    private static InterviewStatisticsRow statisticsRow() {
        InterviewStatisticsRow row = new InterviewStatisticsRow();
        row.setTotalSessions(4L);
        row.setCompletedSessions(3L);
        row.setInProgressSessions(1L);
        row.setAnsweredRounds(8L);
        row.setAverageTotalScore(76.5);
        row.setAverageAccuracyScore(78.0);
        row.setAverageCompletenessScore(72.0);
        row.setAverageClarityScore(80.0);
        return row;
    }
}
