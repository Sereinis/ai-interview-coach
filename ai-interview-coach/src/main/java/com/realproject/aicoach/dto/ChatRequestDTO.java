package com.realproject.aicoach.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatRequestDTO(
        @NotBlank(message = "message must not be blank")
        String message
) {
}
