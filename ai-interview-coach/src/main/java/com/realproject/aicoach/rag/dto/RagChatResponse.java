package com.realproject.aicoach.rag.dto;

import java.util.List;

public record RagChatResponse(
        String answer,
        List<KnowledgeSearchResult> sources
) {
}
