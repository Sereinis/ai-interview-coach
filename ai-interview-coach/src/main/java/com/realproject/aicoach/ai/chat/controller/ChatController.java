package com.realproject.aicoach.ai.chat.controller;

import com.realproject.aicoach.ai.chat.dto.ChatRequestDTO;
import com.realproject.aicoach.ai.chat.dto.ChatResponse;
import com.realproject.aicoach.ai.chat.ChatService;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/chat")
@Slf4j
@Hidden
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequestDTO request) {
        String message = request.message();
        log.info("chat request: {}", message);
        String content = chatService.chat(message);
        log.info("chat response: {}", content);
        return new ChatResponse(content);
    }

    @PostMapping(
            value = "/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public Flux<String> streamChat(
            @Valid @RequestBody ChatRequestDTO request
    ) {
        return chatService.streamChat(request.message());
    }
}
