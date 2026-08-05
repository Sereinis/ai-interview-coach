package com.realproject.aicoach.service;

import com.realproject.aicoach.ai.interview.mapper.InterviewRoundMapper;
import com.realproject.aicoach.ai.interview.mapper.InterviewSessionMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class InterviewHistoryMapperTest {

    @Autowired
    private InterviewSessionMapper sessionMapper;

    @Autowired
    private InterviewRoundMapper roundMapper;

    @Test
    void executesHistoryQueriesAgainstPostgreSql() {
        long total = sessionMapper.count(-1L, null);

        assertTrue(total >= 0);
        assertNotNull(sessionMapper.findPage(-1L, null, 10, 0));
        assertNotNull(sessionMapper.aggregateStatistics(-1L));
        assertNotNull(roundMapper.findMissingPointsJson(-1L));
    }
}
