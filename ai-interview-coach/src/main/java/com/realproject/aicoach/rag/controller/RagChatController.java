package com.realproject.aicoach.rag.controller;

import com.realproject.aicoach.rag.dto.RagChatRequest;
import com.realproject.aicoach.rag.dto.RagChatResponse;
import com.realproject.aicoach.rag.dto.RagStreamEvent;
import com.realproject.aicoach.rag.service.RagChatService;
import com.realproject.aicoach.auth.security.AuthenticatedUser;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import reactor.core.publisher.Flux;
import org.springframework.http.codec.ServerSentEvent;

@RestController
@RequestMapping("/api/rag/chat")
public class RagChatController {

    private final RagChatService ragChatService;

    public RagChatController(RagChatService ragChatService) {
        this.ragChatService = ragChatService;
    }

    /**
     * 处理用户问题，返回固定格式的响应
     * @param request 用户问题
     * @return 固答
     */
    @PostMapping
    public RagChatResponse chat(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody RagChatRequest request) {
        return ragChatService.chat(user.id(), request);
    }

    /**
     * 处理用户问题，返回流式响应
     * @param request 用户问题
     * @return 流式响应
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<RagStreamEvent>> streamChat(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody RagChatRequest request) {
        return ragChatService.streamChatEvents(user.id(), request)
                .map(event -> ServerSentEvent.<RagStreamEvent>builder()
                        .event(event.type())
                        .data(event)
                        .build());
    }
}
