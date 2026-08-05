package com.realproject.aicoach.ai.interview.mapper;

import com.realproject.aicoach.ai.interview.entity.InterviewRound;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InterviewRoundMapper {

    //插入并返回对话
    InterviewRound insertAndReturn(InterviewRound round);

    //通过面试id查找对话
    List<InterviewRound> findBySessionId(Long sessionId);

    //寻找答案为空的对话
    InterviewRound findCurrentUnanswered(Long sessionId);

    int updateEvaluation(InterviewRound round);

    List<String> findMissingPointsJson(@Param("userId") Long userId);
}
