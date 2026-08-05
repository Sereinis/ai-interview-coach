package com.realproject.aicoach.ai.interview.service.impl;

import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpModelResult;
import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpResponse;
import com.realproject.aicoach.ai.interview.exception.InterviewErrorCode;
import com.realproject.aicoach.ai.interview.exception.InterviewException;
import com.realproject.aicoach.ai.interview.model.InterviewFollowUpModel;
import com.realproject.aicoach.ai.interview.service.InterviewFollowUpService;
import com.realproject.aicoach.rag.dto.KnowledgeSearchRequest;
import com.realproject.aicoach.rag.dto.KnowledgeSearchResult;
import com.realproject.aicoach.rag.retriever.KnowledgeRetriever;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class RagInterviewFollowUpService implements InterviewFollowUpService {

    private final KnowledgeRetriever knowledgeRetriever;
    private final InterviewFollowUpModel followUpModel;

    public RagInterviewFollowUpService(KnowledgeRetriever knowledgeRetriever,
                                       InterviewFollowUpModel followUpModel) {
        this.knowledgeRetriever = knowledgeRetriever;
        this.followUpModel = followUpModel;
    }

    @Override
    public InterviewFollowUpResponse generate(InterviewFollowUpRequest request) {
        String retrievalQuery = buildRetrievalQuery(request);
        List<KnowledgeSearchResult> sources = knowledgeRetriever.search(request.userId(),
                new KnowledgeSearchRequest(retrievalQuery,
                        request.effectiveTopK(), request.effectiveMinScore()));

        if (sources.isEmpty()) {
            throw new InterviewException(InterviewErrorCode.INTERVIEW_CONTEXT_NOT_FOUND,
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "No relevant knowledge was found for the follow-up question");
        }

        InterviewFollowUpModelResult result;
        try {
            result = followUpModel.generate(
                    request.previousQuestion(), request.previousAnswer(), request.topic(),
                    request.missingPoints(), sources);
        } catch (InterviewException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new InterviewException(InterviewErrorCode.INTERVIEW_FOLLOW_UP_FAILED,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to generate an interview follow-up question", exception);
        }

        validateModelResult(result, request.previousQuestion());
        return new InterviewFollowUpResponse(
                result.question().trim(),
                result.targetPoint().trim(),
                result.reason().trim(),
                result.referenceAnswer().trim(),
                List.copyOf(sources));
    }

    private String buildRetrievalQuery(InterviewFollowUpRequest request) {
        return request.topic().trim()
                + "\n" + request.previousQuestion().trim()
                + "\n" + String.join("\n", request.missingPoints());
    }

    private void validateModelResult(InterviewFollowUpModelResult result,
                                     String previousQuestion) {
        if (result == null
                || !StringUtils.hasText(result.question())
                || !StringUtils.hasText(result.targetPoint())
                || !StringUtils.hasText(result.reason())
                || !StringUtils.hasText(result.referenceAnswer())
                || result.question().trim().equalsIgnoreCase(previousQuestion.trim())) {
            throw new InterviewException(InterviewErrorCode.INVALID_FOLLOW_UP_RESULT,
                    HttpStatus.BAD_GATEWAY,
                    "The model returned an invalid follow-up question");
        }
    }
}
