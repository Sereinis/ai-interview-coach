package com.realproject.aicoach.ai.interview.dto;

/** 模型生成的追问内容，不包含由服务端维护的知识来源。 */
public record InterviewFollowUpModelResult(
        String question,
        String targetPoint,
        String reason,
        String referenceAnswer
) {
}
