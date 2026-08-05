package com.realproject.aicoach.auth.dto;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String email,
        String role,
        String status,
        LocalDateTime createdAt
) {
}
