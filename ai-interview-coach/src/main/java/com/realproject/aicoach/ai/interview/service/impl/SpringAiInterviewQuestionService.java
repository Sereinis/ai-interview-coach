package com.realproject.aicoach.ai.interview.service.impl;

import com.realproject.aicoach.ai.interview.service.InterviewQuestionService;
import com.realproject.aicoach.ai.interview.dto.InterviewQuestionRequest;
import com.realproject.aicoach.ai.interview.dto.InterviewQuestionResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class SpringAiInterviewQuestionService implements InterviewQuestionService {
    private static final String SYSTEM_PROMPT = """
            你是一名 Java 后端面试官。
            请根据用户指定的知识点和难度生成一道面试题。
            题目应该适合 Java 后端实习生。
            参考答案必须准确、清晰。
            keyPoints 应包含 3 到 5 个关键知识点。
            """;
    private final ChatClient chatClient;
    public SpringAiInterviewQuestionService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }
    @Override
    public InterviewQuestionResponse generate(InterviewQuestionRequest interviewQuestionRequest) {
        String topic = interviewQuestionRequest.topic();
        String difficulty = interviewQuestionRequest.difficulty();
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(user -> user
                        .text("""
                                请生成一道面试题。
                                知识点：{topic}
                                难度：{difficulty}
                                """)
                        .param("topic", topic)
                        .param("difficulty", difficulty))
                .call()
                .entity(InterviewQuestionResponse.class);
    }
}
