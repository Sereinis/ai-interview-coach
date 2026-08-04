package com.realproject.aicoach.knowledge.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateKnowledgeDocumentRequest {
    @NotBlank String title;
    @NotBlank String sourceType;
    String fileName;
    @NotBlank String status;
}
