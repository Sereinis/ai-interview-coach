package com.realproject.aicoach.ai.embedding.controller;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/embedding")
@Hidden
public class EmbeddingController {

    private final EmbeddingModel embeddingModel;

    public EmbeddingController(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @GetMapping("/test")
    public Map<String, Object> test(@RequestParam(defaultValue = "Spring AI") String text) {
        float[] vector = embeddingModel.embed(text);
        log.info("embedding generated, textLength={}, dimensions={}", text.length(), vector.length);
        return Map.of(
                "textLength", text.length(),
                "dimensions", vector.length,
                "preview", Arrays.copyOf(vector, Math.min(5, vector.length))
        );
    }
}
