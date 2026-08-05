package com.realproject.aicoach.knowledge.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeDocument {
    Long id;
    Long userId;
    String title;
    String sourceType;
    String fileName;
    String storagePath;
    String contentHash;
    String status;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
