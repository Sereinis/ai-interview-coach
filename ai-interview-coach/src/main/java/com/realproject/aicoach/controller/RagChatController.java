package com.realproject.aicoach.controller;

import com.realproject.aicoach.dto.RagChatRequest;
import com.realproject.aicoach.dto.RagChatResponse;
import com.realproject.aicoach.service.RagChatService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rag/chat")
public class RagChatController {

    private final RagChatService ragChatService;

    public RagChatController(RagChatService ragChatService) {
        this.ragChatService = ragChatService;
    }

    @PostMapping
    public RagChatResponse chat(@Valid @RequestBody RagChatRequest request) {
        return ragChatService.chat(request);
    }
}
