package com.realproject.aicoach.ai.interview.service.impl;

import com.realproject.aicoach.ai.interview.entity.InterviewRound;
import com.realproject.aicoach.ai.interview.entity.InterviewSession;
import com.realproject.aicoach.ai.interview.exception.InterviewErrorCode;
import com.realproject.aicoach.ai.interview.exception.InterviewException;
import com.realproject.aicoach.ai.interview.mapper.InterviewRoundMapper;
import com.realproject.aicoach.ai.interview.mapper.InterviewSessionMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 将会话写入数据库，不包含外部模型调用。 */
@Service
public class InterviewSessionPersistenceService {

    private final InterviewSessionMapper sessionMapper;
    private final InterviewRoundMapper roundMapper;

    public InterviewSessionPersistenceService(InterviewSessionMapper sessionMapper,
                                              InterviewRoundMapper roundMapper) {
        this.sessionMapper = sessionMapper;
        this.roundMapper = roundMapper;
    }

    @Transactional
    public Long createSession(InterviewSession session, InterviewRound initialRound) {
        InterviewSession savedSession = sessionMapper.insertAndReturn(session);
        initialRound.setSessionId(savedSession.getId());
        roundMapper.insertAndReturn(initialRound);
        return savedSession.getId();
    }

    @Transactional
    public void saveAnswerAndTransition(InterviewRound answeredRound,
                                        InterviewRound nextRound,
                                        boolean completeSession) {
        if (roundMapper.updateEvaluation(answeredRound) == 0) {
            throw new InterviewException(InterviewErrorCode.INTERVIEW_ROUND_ALREADY_ANSWERED,
                    HttpStatus.CONFLICT, "This interview round has already been answered");
        }
        if (nextRound != null) {
            roundMapper.insertAndReturn(nextRound);
        }
        if (completeSession) {
            sessionMapper.updateStatus(answeredRound.getSessionId(),
                    answeredRound.getUserId(), "COMPLETED");
        }
    }
}
