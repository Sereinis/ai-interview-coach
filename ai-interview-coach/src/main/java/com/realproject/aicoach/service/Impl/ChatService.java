package com.realproject.aicoach.service.Impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
@Slf4j
public class ChatService {

    private final ChatClient chatClient;

    public ChatService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    /**
     * 调用聊天模型
     * @param message 用户消息
     * @return 聊天模型回复
     */
    public String chat(String message) {
        log.info("用户消息: {}", message);
        String content = chatClient.prompt()
                .user(message)
                .call()
                .content();

        return content;
    }

    /**
     * 调用聊天模型
     * @param systemMessage 系统提示
     * @param userMessage 用户消息
     * @return 聊天模型回复
     */
    public String chat(String systemMessage, String userMessage) {
        return chatClient.prompt()
                .system(systemMessage)
                .user(userMessage)
                .call()
                .content();
    }

    /**
     * 调用聊天模型，返回流式回复
     * @param message 用户消息
     * @return 流式回复
     */
    public Flux<String> streamChat(String message) {
        log.info("用户消息: {}", message);
        return chatClient.prompt()
                .user(message)
                .stream()
                .content();
    }
}
