package com.realproject.aicoach.ai.interview.dto;

import java.util.List;

/** 聊天模型返回的结构化评估结果，不包含由服务端维护的知识来源。 */
public record InterviewEvaluationModelResult(
        Integer totalScore,
        Integer accuracyScore,
        Integer completenessScore,
        Integer clarityScore,
        List<String> strengths,
        List<String> missingPoints,
        String improvementAdvice,
        String referenceAnswer
) {
}
