package com.realproject.aicoach.ai.embedding.impl;

import com.realproject.aicoach.ai.embedding.EmbeddingService;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import com.realproject.aicoach.rag.exception.RagErrorCode;
import com.realproject.aicoach.rag.exception.RagException;

import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class SpringAiEmbeddingService implements EmbeddingService {

    private final EmbeddingModel embeddingModel;

    public SpringAiEmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @Override
    public String embedAsPgVector(String text) {
        if (!StringUtils.hasText(text)) {
            throw new IllegalArgumentException("text to embed must not be blank");
        }
        float[] vector;
        try {
            vector = embeddingModel.embed(text);
        } catch (RuntimeException exception) {
            throw new RagException(RagErrorCode.EMBEDDING_FAILED,
                    "Embedding 生成失败，请稍后重试。", exception);
        }
        if (vector.length != 1024) {
            throw new IllegalStateException(
                    "unexpected embedding dimensions: " + vector.length + ", expected 1024");
        }
        return "[" + IntStream.range(0, vector.length)
                .mapToObj(i -> String.format(Locale.ROOT, "%.9f", vector[i]))
                .collect(Collectors.joining(",")) + "]";
    }
}

