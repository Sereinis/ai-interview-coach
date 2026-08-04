package com.realproject.aicoach.knowledge.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建知识文档请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateKnowledgeDocumentRequest {
        @NotBlank String title;
        @NotBlank String sourceType;
        String fileName;
}
