package com.realproject.aicoach.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.realproject.aicoach.ai.interview.dto.CreateInterviewSessionRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationResponse;
import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpResponse;
import com.realproject.aicoach.ai.interview.dto.InterviewQuestionResponse;
import com.realproject.aicoach.ai.interview.dto.InterviewSessionResponse;
import com.realproject.aicoach.ai.interview.dto.SubmitInterviewAnswerRequest;
import com.realproject.aicoach.ai.interview.entity.InterviewRound;
import com.realproject.aicoach.ai.interview.entity.InterviewSession;
import com.realproject.aicoach.ai.interview.exception.InterviewErrorCode;
import com.realproject.aicoach.ai.interview.exception.InterviewException;
import com.realproject.aicoach.ai.interview.mapper.InterviewRoundMapper;
import com.realproject.aicoach.ai.interview.mapper.InterviewSessionMapper;
import com.realproject.aicoach.ai.interview.service.InterviewEvaluationService;
import com.realproject.aicoach.ai.interview.service.InterviewFollowUpService;
import com.realproject.aicoach.ai.interview.service.InterviewQuestionService;
import com.realproject.aicoach.ai.interview.service.impl.InterviewSessionServiceImpl;
import com.realproject.aicoach.ai.interview.service.impl.InterviewSessionPersistenceService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InterviewSessionServiceImplTest {

    @Test
    void hidesAnotherUsersSessionAsNotFound() {
        InterviewSessionMapper sessionMapper = mock(InterviewSessionMapper.class);
        InterviewRoundMapper roundMapper = mock(InterviewRoundMapper.class);
        when(sessionMapper.findByIdAndUserId(99L, 7L)).thenReturn(null);

        InterviewException exception = assertThrows(InterviewException.class,
                () -> service(sessionMapper, roundMapper,
                        mock(InterviewQuestionService.class),
                        mock(InterviewEvaluationService.class),
                        mock(InterviewFollowUpService.class))
                        .findById(7L, 99L));

        assertEquals(InterviewErrorCode.INTERVIEW_SESSION_NOT_FOUND,
                exception.getCode());
        verify(sessionMapper).findByIdAndUserId(99L, 7L);
    }

    @Test
    void createsSessionAndPersistsInitialQuestion() {
        InterviewSessionMapper sessionMapper = mock(InterviewSessionMapper.class);
        InterviewRoundMapper roundMapper = mock(InterviewRoundMapper.class);
        InterviewQuestionService questionService = mock(InterviewQuestionService.class);
        when(questionService.generate(any())).thenReturn(
                new InterviewQuestionResponse("HashMap 的底层原理是什么？",
                        "参考答案", List.of("数组", "链表")));
        InterviewSession session = session(1L, "IN_PROGRESS", 3);
        when(sessionMapper.insertAndReturn(any())).thenReturn(session);
        when(sessionMapper.findByIdAndUserId(1L, 7L)).thenReturn(session);
        when(roundMapper.insertAndReturn(any())).thenAnswer(invocation -> {
            InterviewRound round = invocation.getArgument(0);
            round.setId(10L);
            return round;
        });
        when(roundMapper.findBySessionId(1L)).thenReturn(List.of(
                round(10L, 1, null)));

        InterviewSessionResponse response = service(sessionMapper, roundMapper,
                questionService, mock(InterviewEvaluationService.class),
                mock(InterviewFollowUpService.class))
                .create(7L, new CreateInterviewSessionRequest(
                        "Java 集合", "MEDIUM", 3));

        assertEquals(1L, response.id());
        assertEquals("INITIAL", response.rounds().getFirst().questionType());
        assertEquals(null, response.rounds().getFirst().referenceAnswer());
        ArgumentCaptor<InterviewRound> captor = ArgumentCaptor.forClass(InterviewRound.class);
        verify(roundMapper).insertAndReturn(captor.capture());
        assertEquals("HashMap 的底层原理是什么？", captor.getValue().getQuestion());
        ArgumentCaptor<InterviewSession> sessionCaptor =
                ArgumentCaptor.forClass(InterviewSession.class);
        verify(sessionMapper).insertAndReturn(sessionCaptor.capture());
        assertEquals(7L, sessionCaptor.getValue().getUserId());
    }

    @Test
    void savesEvaluationAndCreatesFollowUpRound() {
        InterviewSessionMapper sessionMapper = mock(InterviewSessionMapper.class);
        InterviewRoundMapper roundMapper = mock(InterviewRoundMapper.class);
        InterviewEvaluationService evaluationService = mock(InterviewEvaluationService.class);
        InterviewFollowUpService followUpService = mock(InterviewFollowUpService.class);
        InterviewSession session = session(1L, "IN_PROGRESS", 3);
        InterviewRound current = round(10L, 1, null);
        when(sessionMapper.findByIdAndUserId(1L, 7L)).thenReturn(session);
        when(roundMapper.findCurrentUnanswered(1L)).thenReturn(current);
        when(roundMapper.updateEvaluation(any())).thenReturn(1);
        when(evaluationService.evaluate(any())).thenReturn(evaluationWithMissingPoints());
        when(followUpService.generate(any())).thenReturn(
                new InterviewFollowUpResponse(
                        "HashMap 什么时候会树化？", "树化条件",
                        "上一轮遗漏了树化条件。", "参考答案", List.of()));
        when(roundMapper.insertAndReturn(any())).thenAnswer(invocation -> invocation.getArgument(0));
        InterviewRound answered = round(10L, 1, "HashMap 使用数组保存数据。");
        InterviewRound followUp = InterviewRound.builder()
                .id(11L).sessionId(1L).roundNumber(2).questionType("FOLLOW_UP")
                .question("HashMap 什么时候会树化？").build();
        when(roundMapper.findBySessionId(1L)).thenReturn(List.of(answered, followUp));

        InterviewSessionResponse response = service(sessionMapper, roundMapper,
                mock(InterviewQuestionService.class), evaluationService, followUpService)
                .submitAnswer(7L, 1L,
                        new SubmitInterviewAnswerRequest("HashMap 使用数组保存数据。", null, null));

        assertEquals(2, response.rounds().size());
        verify(followUpService).generate(any());
        ArgumentCaptor<InterviewRound> captor = ArgumentCaptor.forClass(InterviewRound.class);
        verify(roundMapper).updateEvaluation(captor.capture());
        assertEquals(70, captor.getValue().getTotalScore());
        assertEquals("[\"说明了数组\"]", captor.getValue().getStrengthsJson());
    }

    @Test
    void completesSessionAtMaximumRound() {
        InterviewSessionMapper sessionMapper = mock(InterviewSessionMapper.class);
        InterviewRoundMapper roundMapper = mock(InterviewRoundMapper.class);
        InterviewEvaluationService evaluationService = mock(InterviewEvaluationService.class);
        InterviewFollowUpService followUpService = mock(InterviewFollowUpService.class);
        InterviewSession inProgress = session(1L, "IN_PROGRESS", 1);
        InterviewSession completed = session(1L, "COMPLETED", 1);
        when(sessionMapper.findByIdAndUserId(1L, 7L))
                .thenReturn(inProgress, completed);
        when(roundMapper.findCurrentUnanswered(1L)).thenReturn(round(10L, 1, null));
        when(roundMapper.updateEvaluation(any())).thenReturn(1);
        when(evaluationService.evaluate(any())).thenReturn(evaluationWithMissingPoints());
        when(roundMapper.findBySessionId(1L)).thenReturn(List.of(
                round(10L, 1, "回答")));

        InterviewSessionResponse response = service(sessionMapper, roundMapper,
                mock(InterviewQuestionService.class), evaluationService, followUpService)
                .submitAnswer(7L, 1L,
                        new SubmitInterviewAnswerRequest("回答", 3, 0.55));

        assertEquals("COMPLETED", response.status());
        verify(sessionMapper).updateStatus(1L, 7L, "COMPLETED");
        verify(followUpService, never()).generate(any());
    }

    private static InterviewSessionServiceImpl service(
            InterviewSessionMapper sessionMapper,
            InterviewRoundMapper roundMapper,
            InterviewQuestionService questionService,
            InterviewEvaluationService evaluationService,
            InterviewFollowUpService followUpService) {
        InterviewSessionPersistenceService persistenceService =
                new InterviewSessionPersistenceService(sessionMapper, roundMapper);
        return new InterviewSessionServiceImpl(sessionMapper, roundMapper, questionService,
                evaluationService, followUpService, persistenceService, new ObjectMapper());
    }

    private static InterviewSession session(Long id, String status, int maxRounds) {
        return InterviewSession.builder()
                .id(id).topic("Java 集合").difficulty("MEDIUM")
                .userId(7L).status(status).maxRounds(maxRounds).build();
    }

    private static InterviewRound round(Long id, int number, String answer) {
        return InterviewRound.builder()
                .id(id).sessionId(1L).roundNumber(number).questionType("INITIAL")
                .question("HashMap 的底层原理是什么？").answer(answer).build();
    }

    private static InterviewEvaluationResponse evaluationWithMissingPoints() {
        return new InterviewEvaluationResponse(
                70, 75, 60, 80,
                List.of("说明了数组"), List.of("没有说明树化条件"),
                "补充树化条件。", "参考答案", List.of());
    }
}
