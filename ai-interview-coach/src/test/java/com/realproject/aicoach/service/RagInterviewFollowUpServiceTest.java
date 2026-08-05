package com.realproject.aicoach.service;

import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpModelResult;
import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpResponse;
import com.realproject.aicoach.ai.interview.exception.InterviewErrorCode;
import com.realproject.aicoach.ai.interview.exception.InterviewException;
import com.realproject.aicoach.ai.interview.model.InterviewFollowUpModel;
import com.realproject.aicoach.ai.interview.service.impl.RagInterviewFollowUpService;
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

class RagInterviewFollowUpServiceTest {

    @Test
    void retrievesKnowledgeAndReturnsFollowUpQuestion() {
        KnowledgeRetriever retriever = mock(KnowledgeRetriever.class);
        InterviewFollowUpModel model = mock(InterviewFollowUpModel.class);
        List<KnowledgeSearchResult> sources = List.of(source());
        when(retriever.search(org.mockito.ArgumentMatchers.eq(7L),
                any(KnowledgeSearchRequest.class))).thenReturn(sources);
        when(model.generate(any(), any(), any(), any(), any())).thenReturn(validResult());

        InterviewFollowUpResponse response = new RagInterviewFollowUpService(retriever, model)
                .generate(request());

        assertEquals("HashMap 在什么条件下会把链表转换为红黑树？", response.question());
        assertEquals("红黑树转换条件", response.targetPoint());
        assertEquals(sources, response.sources());
        verify(model).generate(
                "HashMap 的底层原理是什么？",
                "HashMap 使用数组保存数据。",
                "Java 集合",
                List.of("没有说明红黑树转换条件"),
                sources);
    }

    @Test
    void doesNotCallModelWhenKnowledgeIsMissing() {
        KnowledgeRetriever retriever = mock(KnowledgeRetriever.class);
        InterviewFollowUpModel model = mock(InterviewFollowUpModel.class);
        when(retriever.search(org.mockito.ArgumentMatchers.eq(7L),
                any(KnowledgeSearchRequest.class))).thenReturn(List.of());

        InterviewException exception = assertThrows(InterviewException.class,
                () -> new RagInterviewFollowUpService(retriever, model).generate(request()));

        assertEquals(InterviewErrorCode.INTERVIEW_CONTEXT_NOT_FOUND, exception.getCode());
        verify(model, never()).generate(any(), any(), any(), any(), any());
    }

    @Test
    void rejectsQuestionThatRepeatsPreviousQuestion() {
        KnowledgeRetriever retriever = mock(KnowledgeRetriever.class);
        InterviewFollowUpModel model = mock(InterviewFollowUpModel.class);
        when(retriever.search(org.mockito.ArgumentMatchers.eq(7L),
                any(KnowledgeSearchRequest.class))).thenReturn(List.of(source()));
        when(model.generate(any(), any(), any(), any(), any())).thenReturn(
                new InterviewFollowUpModelResult(
                        " HashMap 的底层原理是什么？ ",
                        "HashMap", "继续考查", "参考答案"));

        InterviewException exception = assertThrows(InterviewException.class,
                () -> new RagInterviewFollowUpService(retriever, model).generate(request()));

        assertEquals(InterviewErrorCode.INVALID_FOLLOW_UP_RESULT, exception.getCode());
    }

    @Test
    void convertsModelFailureToInterviewException() {
        KnowledgeRetriever retriever = mock(KnowledgeRetriever.class);
        InterviewFollowUpModel model = mock(InterviewFollowUpModel.class);
        when(retriever.search(org.mockito.ArgumentMatchers.eq(7L),
                any(KnowledgeSearchRequest.class))).thenReturn(List.of(source()));
        when(model.generate(any(), any(), any(), any(), any()))
                .thenThrow(new RuntimeException("provider unavailable"));

        InterviewException exception = assertThrows(InterviewException.class,
                () -> new RagInterviewFollowUpService(retriever, model).generate(request()));

        assertEquals(InterviewErrorCode.INTERVIEW_FOLLOW_UP_FAILED, exception.getCode());
    }

    private static InterviewFollowUpRequest request() {
        return new InterviewFollowUpRequest(
                7L,
                "HashMap 的底层原理是什么？",
                "HashMap 使用数组保存数据。",
                "Java 集合",
                List.of("没有说明红黑树转换条件"),
                3, 0.55);
    }

    private static KnowledgeSearchResult source() {
        return new KnowledgeSearchResult(1L, 2L, "Java 集合", 0,
                "链表长度达到 8 且数组容量至少为 64 时会树化。", 20, 0.91, null);
    }

    private static InterviewFollowUpModelResult validResult() {
        return new InterviewFollowUpModelResult(
                "HashMap 在什么条件下会把链表转换为红黑树？",
                "红黑树转换条件",
                "上一轮回答没有说明树化条件。",
                "链表长度达到 8 且数组容量至少为 64 时会树化。");
    }
}
