package com.realproject.aicoach.service;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;

    public EmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public String embedAsPgVector(String text) {
        if (!StringUtils.hasText(text)) {
            throw new IllegalArgumentException("text to embed must not be blank");
        }
        float[] vector = embeddingModel.embed(text);
        if (vector.length != 1024) {
            throw new IllegalStateException(
                    "unexpected embedding dimensions: " + vector.length + ", expected 1024");
        }
        return "[" + IntStream.range(0, vector.length)
                .mapToObj(i -> String.format(Locale.ROOT, "%.9f", vector[i]))
                .collect(Collectors.joining(",")) + "]";
    }
}
