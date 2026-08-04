package com.realproject.aicoach.ai.chat;

import reactor.core.publisher.Flux;

public interface ChatService {
    String chat(String message);

    String chat(String systemMessage, String userMessage);

    Flux<String> streamChat(String message);

    Flux<String> streamChat(String systemMessage, String userMessage);
}
