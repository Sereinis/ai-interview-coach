package com.realproject.aicoach.ai.interview.mapper;

import com.realproject.aicoach.ai.interview.entity.InterviewSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface InterviewSessionMapper {

    InterviewSession insertAndReturn(InterviewSession session);

    InterviewSession findById(Long id);

    int updateStatus(@Param("id") Long id, @Param("status") String status);
}

