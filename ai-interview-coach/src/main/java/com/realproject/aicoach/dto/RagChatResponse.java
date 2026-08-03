package com.realproject.aicoach.dto;

import java.util.List;

public record RagChatResponse(
        String answer,
        List<KnowledgeSearchResult> sources
) {
}
