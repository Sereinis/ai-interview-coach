package com.realproject.aicoach.ai.interview.service.impl;

import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationModelResult;
import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationResponse;
import com.realproject.aicoach.ai.interview.exception.InterviewErrorCode;
import com.realproject.aicoach.ai.interview.exception.InterviewException;
import com.realproject.aicoach.ai.interview.model.InterviewEvaluationModel;
import com.realproject.aicoach.ai.interview.service.InterviewEvaluationService;
import com.realproject.aicoach.rag.dto.KnowledgeSearchRequest;
import com.realproject.aicoach.rag.dto.KnowledgeSearchResult;
import com.realproject.aicoach.rag.retriever.KnowledgeRetriever;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class RagInterviewEvaluationService implements InterviewEvaluationService {

    private final KnowledgeRetriever knowledgeRetriever;
    private final InterviewEvaluationModel evaluationModel;

    public RagInterviewEvaluationService(KnowledgeRetriever knowledgeRetriever,
                                         InterviewEvaluationModel evaluationModel) {
        this.knowledgeRetriever = knowledgeRetriever;
        this.evaluationModel = evaluationModel;
    }

    @Override
    public InterviewEvaluationResponse evaluate(InterviewEvaluationRequest request) {
        String retrievalQuery = request.topic().trim() + "\n" + request.question().trim();
        List<KnowledgeSearchResult> sources = knowledgeRetriever.search(request.userId(),
                new KnowledgeSearchRequest(retrievalQuery,
                        request.effectiveTopK(), request.effectiveMinScore()));

        if (sources.isEmpty()) {
            throw new InterviewException(InterviewErrorCode.INTERVIEW_CONTEXT_NOT_FOUND,
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "No relevant knowledge was found for this interview question");
        }

        InterviewEvaluationModelResult result;
        try {
            result = evaluationModel.evaluate(request.question(), request.answer(),
                    request.topic(), sources);
        } catch (InterviewException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new InterviewException(InterviewErrorCode.INTERVIEW_EVALUATION_FAILED,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to evaluate the interview answer", exception);
        }

        validateModelResult(result);
        return new InterviewEvaluationResponse(
                result.totalScore(),
                result.accuracyScore(),
                result.completenessScore(),
                result.clarityScore(),
                List.copyOf(result.strengths()),
                List.copyOf(result.missingPoints()),
                result.improvementAdvice().trim(),
                result.referenceAnswer().trim(),
                List.copyOf(sources));
    }

    private void validateModelResult(InterviewEvaluationModelResult result) {
        if (result == null
                || !validScore(result.totalScore())
                || !validScore(result.accuracyScore())
                || !validScore(result.completenessScore())
                || !validScore(result.clarityScore())
                || result.strengths() == null
                || result.missingPoints() == null
                || !StringUtils.hasText(result.improvementAdvice())
                || !StringUtils.hasText(result.referenceAnswer())) {
            throw new InterviewException(InterviewErrorCode.INVALID_EVALUATION_RESULT,
                    HttpStatus.BAD_GATEWAY,
                    "The model returned an invalid evaluation result");
        }
    }

    private boolean validScore(Integer score) {
        return score != null && score >= 0 && score <= 100;
    }
}
