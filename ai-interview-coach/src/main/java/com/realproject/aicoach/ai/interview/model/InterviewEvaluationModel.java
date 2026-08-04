package com.realproject.aicoach.ai.interview.model;

import com.realproject.aicoach.ai.interview.dto.InterviewEvaluationModelResult;
import com.realproject.aicoach.rag.dto.KnowledgeSearchResult;

import java.util.List;

public interface InterviewEvaluationModel {

    InterviewEvaluationModelResult evaluate(String question,
                                             String answer,
                                             String topic,
                                             List<KnowledgeSearchResult> sources);
}
