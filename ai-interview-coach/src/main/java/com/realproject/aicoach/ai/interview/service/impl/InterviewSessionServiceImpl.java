package com.realproject.aicoach.ai.interview.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.realproject.aicoach.ai.interview.dto.CreateInterviewSessionRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationResponse;
import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpResponse;
import com.realproject.aicoach.ai.interview.dto.InterviewQuestionRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewQuestionResponse;
import com.realproject.aicoach.ai.interview.dto.InterviewRoundResponse;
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
import com.realproject.aicoach.ai.interview.service.InterviewSessionService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InterviewSessionServiceImpl implements InterviewSessionService {

    private static final String IN_PROGRESS = "IN_PROGRESS";
    private static final String COMPLETED = "COMPLETED";

    private final InterviewSessionMapper sessionMapper;
    private final InterviewRoundMapper roundMapper;
    private final InterviewQuestionService questionService;
    private final InterviewEvaluationService evaluationService;
    private final InterviewFollowUpService followUpService;
    private final InterviewSessionPersistenceService persistenceService;
    private final ObjectMapper objectMapper;

    public InterviewSessionServiceImpl(InterviewSessionMapper sessionMapper,
                                       InterviewRoundMapper roundMapper,
                                       InterviewQuestionService questionService,
                                       InterviewEvaluationService evaluationService,
                                       InterviewFollowUpService followUpService,
                                       InterviewSessionPersistenceService persistenceService,
                                       ObjectMapper objectMapper) {
        this.sessionMapper = sessionMapper;
        this.roundMapper = roundMapper;
        this.questionService = questionService;
        this.evaluationService = evaluationService;
        this.followUpService = followUpService;
        this.persistenceService = persistenceService;
        this.objectMapper = objectMapper;
    }

    @Override
    public InterviewSessionResponse create(
            Long userId, CreateInterviewSessionRequest request) {
        //调用模型生成问题
        InterviewQuestionResponse generatedQuestion;
        try {
            generatedQuestion = questionService.generate(
                    new InterviewQuestionRequest(request.topic().trim(), request.difficulty()));
        } catch (RuntimeException exception) {
            throw new InterviewException(InterviewErrorCode.INTERVIEW_SESSION_CREATION_FAILED,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to generate the initial interview question", exception);
        }
        if (generatedQuestion == null || generatedQuestion.question() == null
                || generatedQuestion.question().isBlank()) {
            throw new InterviewException(InterviewErrorCode.INVALID_SESSION_QUESTION,
                    HttpStatus.BAD_GATEWAY,
                    "The model returned an invalid initial interview question");
        }
        //创建Session已及首轮对话
        InterviewSession session = InterviewSession.builder()
                .userId(userId)
                .topic(request.topic().trim())
                .difficulty(request.difficulty())
                .status(IN_PROGRESS)
                .maxRounds(request.effectiveMaxRounds())
                .build();
        InterviewRound initialRound = InterviewRound.builder()
                .roundNumber(1)
                .questionType("INITIAL")
                .question(generatedQuestion.question().trim())
                .referenceAnswer(trimToNull(generatedQuestion.referenceAnswer()))
                .build();
        //将会话（包括session）写入数据库，并返回当前会话id
        Long sessionId = persistenceService.createSession(session, initialRound);
        //返回SessionResponse
        return loadResponse(userId, sessionId);
    }

    //通过id查找SessionResponse
    @Override
    public InterviewSessionResponse findById(Long userId, Long sessionId) {
        requireSession(userId, sessionId);
        return loadResponse(userId, sessionId);
    }

    //提交对话答案
    @Override
    public InterviewSessionResponse submitAnswer(Long userId, Long sessionId,
                                                 SubmitInterviewAnswerRequest request) {
        //通过id查找面试，已结束则抛出异常
        InterviewSession session = requireSession(userId, sessionId);
        if (!IN_PROGRESS.equals(session.getStatus())) {
            throw new InterviewException(InterviewErrorCode.INTERVIEW_SESSION_COMPLETED,
                    HttpStatus.CONFLICT, "The interview session is already completed");
        }
        //查找答案为空的会话
        InterviewRound currentRound = roundMapper.findCurrentUnanswered(sessionId);
        if (currentRound == null) {
            throw new InterviewException(InterviewErrorCode.INTERVIEW_ROUND_NOT_FOUND,
                    HttpStatus.CONFLICT,
                    "No unanswered interview round exists for this session");
        }

        //生成evaluationResponse
        InterviewEvaluationResponse evaluation = evaluationService.evaluate(
                new InterviewEvaluationRequest(
                        userId, currentRound.getQuestion(), request.answer(), session.getTopic(),
                        request.effectiveTopK(), request.effectiveMinScore()));

        currentRound.setAnswer(request.answer().trim());
        currentRound.setUserId(userId);
        currentRound.setTotalScore(evaluation.totalScore());
        currentRound.setAccuracyScore(evaluation.accuracyScore());
        currentRound.setCompletenessScore(evaluation.completenessScore());
        currentRound.setClarityScore(evaluation.clarityScore());
        currentRound.setStrengthsJson(writeList(evaluation.strengths()));
        currentRound.setMissingPointsJson(writeList(evaluation.missingPoints()));
        currentRound.setImprovementAdvice(evaluation.improvementAdvice());
        currentRound.setReferenceAnswer(evaluation.referenceAnswer());
        boolean canContinue = !evaluation.missingPoints().isEmpty()
                && currentRound.getRoundNumber() < session.getMaxRounds();
        InterviewRound nextRound = null;
        if (canContinue) {
            InterviewFollowUpResponse followUp = followUpService.generate(
                    new InterviewFollowUpRequest(
                            userId, currentRound.getQuestion(), request.answer(), session.getTopic(),
                            evaluation.missingPoints(), request.effectiveTopK(),
                            request.effectiveMinScore()));
            nextRound = InterviewRound.builder()
                    .sessionId(sessionId)
                    .roundNumber(currentRound.getRoundNumber() + 1)
                    .questionType("FOLLOW_UP")
                    .question(followUp.question())
                    .targetPoint(followUp.targetPoint())
                    .referenceAnswer(followUp.referenceAnswer())
                    .build();
        }
        persistenceService.saveAnswerAndTransition(currentRound, nextRound, !canContinue);
        return loadResponse(userId, sessionId);
    }

    //将面试状态设置为已完成并返回SessionResponse
    @Override
    public InterviewSessionResponse complete(Long userId, Long sessionId) {
        InterviewSession session = requireSession(userId, sessionId);
        if (!COMPLETED.equals(session.getStatus())) {
            sessionMapper.updateStatus(sessionId, userId, COMPLETED);
        }
        return loadResponse(userId, sessionId);
    }

    //通过id查找面试
    private InterviewSession requireSession(Long userId, Long sessionId) {
        InterviewSession session = sessionMapper.findByIdAndUserId(sessionId, userId);
        if (session == null) {
            throw new InterviewException(InterviewErrorCode.INTERVIEW_SESSION_NOT_FOUND,
                    HttpStatus.NOT_FOUND, "Interview session not found: " + sessionId);
        }
        return session;
    }

    //通过面试id查找面试会话,返回面试响应
    private InterviewSessionResponse loadResponse(Long userId, Long sessionId) {
        InterviewSession session = requireSession(userId, sessionId);
        //查找round并转换为roundResponse
        List<InterviewRoundResponse> rounds = roundMapper.findBySessionId(sessionId).stream()
                .map(this::toRoundResponse)
                .toList();
        return new InterviewSessionResponse(
                session.getId(), session.getTopic(), session.getDifficulty(),
                session.getStatus(), session.getMaxRounds(), session.getCreatedAt(),
                session.getUpdatedAt(), rounds);
    }

    //将round转换为roundResponse
    private InterviewRoundResponse toRoundResponse(InterviewRound round) {
        boolean answered = round.getAnswer() != null;
        return new InterviewRoundResponse(
                round.getId(), round.getRoundNumber(), round.getQuestionType(),
                round.getQuestion(), answered ? round.getTargetPoint() : null,
                answered ? round.getReferenceAnswer() : null,
                round.getAnswer(), round.getTotalScore(), round.getAccuracyScore(),
                round.getCompletenessScore(), round.getClarityScore(),
                readList(round.getStrengthsJson()), readList(round.getMissingPointsJson()),
                round.getImprovementAdvice(), round.getAnsweredAt(), round.getCreatedAt());
    }

    private String writeList(List<String> values) {
        try {
            return objectMapper.writeValueAsString(values);
        } catch (JsonProcessingException exception) {
            throw new InterviewException(InterviewErrorCode.INTERVIEW_SESSION_PERSIST_FAILED,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to persist interview evaluation", exception);
        }
    }

    private List<String> readList(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() { });
        } catch (JsonProcessingException exception) {
            throw new InterviewException(InterviewErrorCode.INTERVIEW_SESSION_PERSIST_FAILED,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to read persisted interview evaluation", exception);
        }
    }
    //去除空格后为空则返回null
    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
