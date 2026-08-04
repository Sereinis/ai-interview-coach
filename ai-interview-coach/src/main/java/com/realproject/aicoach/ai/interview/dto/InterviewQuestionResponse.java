package com.realproject.aicoach.ai.interview.dto;

import java.util.List;

/*
* 负责承接模型输出
* 包含面试问题、参考答案和关键知识点
**/
public record InterviewQuestionResponse(
        String question,
        String referenceAnswer,
        List<String> keyPoints
) {
}
