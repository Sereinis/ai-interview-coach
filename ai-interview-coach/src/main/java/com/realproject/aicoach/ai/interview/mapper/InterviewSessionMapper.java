package com.realproject.aicoach.ai.interview.mapper;

import com.realproject.aicoach.ai.interview.entity.InterviewSession;
import com.realproject.aicoach.ai.interview.query.InterviewSessionSummaryRow;
import com.realproject.aicoach.ai.interview.query.InterviewStatisticsRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InterviewSessionMapper {

    InterviewSession insertAndReturn(InterviewSession session);

    InterviewSession findById(Long id);

    int updateStatus(@Param("id") Long id, @Param("status") String status);

    List<InterviewSessionSummaryRow> findPage(@Param("status") String status,
                                              @Param("limit") int limit,
                                              @Param("offset") int offset);

    long count(@Param("status") String status);

    InterviewStatisticsRow aggregateStatistics();
}
