package com.realproject.aicoach.service;

import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationModelResult;
import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationResponse;
import com.realproject.aicoach.ai.interview.exception.InterviewErrorCode;
import com.realproject.aicoach.ai.interview.exception.InterviewException;
import com.realproject.aicoach.ai.interview.model.InterviewEvaluationModel;
import com.realproject.aicoach.ai.interview.service.impl.RagInterviewEvaluationService;
import com.realproject.aicoach.rag.dto.KnowledgeSearchRequest;
import com.realproject.aicoach.rag.dto.KnowledgeSearchResult;
import com.realproject.aicoach.rag.retriever.KnowledgeRetriever;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RagInterviewEvaluationServiceTest {

    @Test
    void retrievesKnowledgeAndReturnsStructuredEvaluation() {
        KnowledgeRetriever retriever = mock(KnowledgeRetriever.class);
        InterviewEvaluationModel model = mock(InterviewEvaluationModel.class);
        List<KnowledgeSearchResult> sources = List.of(source());
        when(retriever.search(org.mockito.ArgumentMatchers.eq(7L),
                any(KnowledgeSearchRequest.class))).thenReturn(sources);
        when(model.evaluate(any(), any(), any(), any())).thenReturn(validResult());

        InterviewEvaluationResponse response = new RagInterviewEvaluationService(retriever, model)
                .evaluate(request());

        assertEquals(78, response.totalScore());
        assertEquals(List.of("说明了数组结构"), response.strengths());
        assertEquals(sources, response.sources());
        verify(model).evaluate("HashMap 的底层原理是什么？",
                "HashMap 使用数组保存数据。", "Java 集合", sources);
    }

    @Test
    void rejectsEvaluationWhenNoKnowledgeIsFound() {
        KnowledgeRetriever retriever = mock(KnowledgeRetriever.class);
        InterviewEvaluationModel model = mock(InterviewEvaluationModel.class);
        when(retriever.search(org.mockito.ArgumentMatchers.eq(7L),
                any(KnowledgeSearchRequest.class))).thenReturn(List.of());

        InterviewException exception = assertThrows(InterviewException.class,
                () -> new RagInterviewEvaluationService(retriever, model).evaluate(request()));

        assertEquals(InterviewErrorCode.INTERVIEW_CONTEXT_NOT_FOUND, exception.getCode());
        verify(model, never()).evaluate(any(), any(), any(), any());
    }

    @Test
    void rejectsOutOfRangeModelScores() {
        KnowledgeRetriever retriever = mock(KnowledgeRetriever.class);
        InterviewEvaluationModel model = mock(InterviewEvaluationModel.class);
        when(retriever.search(org.mockito.ArgumentMatchers.eq(7L),
                any(KnowledgeSearchRequest.class))).thenReturn(List.of(source()));
        when(model.evaluate(any(), any(), any(), any())).thenReturn(
                new InterviewEvaluationModelResult(120, 80, 70, 75,
                        List.of(), List.of(), "建议", "参考答案"));

        InterviewException exception = assertThrows(InterviewException.class,
                () -> new RagInterviewEvaluationService(retriever, model).evaluate(request()));

        assertEquals(InterviewErrorCode.INVALID_EVALUATION_RESULT, exception.getCode());
    }

    @Test
    void convertsModelFailureToInterviewException() {
        KnowledgeRetriever retriever = mock(KnowledgeRetriever.class);
        InterviewEvaluationModel model = mock(InterviewEvaluationModel.class);
        when(retriever.search(org.mockito.ArgumentMatchers.eq(7L),
                any(KnowledgeSearchRequest.class))).thenReturn(List.of(source()));
        when(model.evaluate(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("provider unavailable"));

        InterviewException exception = assertThrows(InterviewException.class,
                () -> new RagInterviewEvaluationService(retriever, model).evaluate(request()));

        assertEquals(InterviewErrorCode.INTERVIEW_EVALUATION_FAILED, exception.getCode());
    }

    private static InterviewEvaluationRequest request() {
        return new InterviewEvaluationRequest(
                7L,
                "HashMap 的底层原理是什么？",
                "HashMap 使用数组保存数据。",
                "Java 集合", 3, 0.55);
    }

    private static KnowledgeSearchResult source() {
        return new KnowledgeSearchResult(1L, 2L, "Java 集合", 0,
                "HashMap 由数组、链表和红黑树组成。", 20, 0.91, null);
    }

    private static InterviewEvaluationModelResult validResult() {
        return new InterviewEvaluationModelResult(
                78, 80, 70, 85,
                List.of("说明了数组结构"),
                List.of("没有说明链表与红黑树"),
                "补充哈希冲突、树化和扩容过程。",
                "HashMap 由数组、链表和红黑树组成。");
    }
}
