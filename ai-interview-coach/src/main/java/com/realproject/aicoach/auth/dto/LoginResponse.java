package com.realproject.aicoach.auth.dto;

public record LoginResponse(
        String tokenType,
        String accessToken,
        long expiresIn,
        String refreshToken,
        long refreshExpiresIn,
        UserResponse user
) {
}
