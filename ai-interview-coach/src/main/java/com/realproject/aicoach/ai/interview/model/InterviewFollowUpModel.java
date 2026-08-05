package com.realproject.aicoach.ai.interview.model;

import com.realproject.aicoach.ai.interview.dto.InterviewFollowUpModelResult;
import com.realproject.aicoach.rag.dto.KnowledgeSearchResult;

import java.util.List;

public interface InterviewFollowUpModel {

    InterviewFollowUpModelResult generate(String previousQuestion,
                                          String previousAnswer,
                                          String topic,
                                          List<String> missingPoints,
                                          List<KnowledgeSearchResult> sources);
}
