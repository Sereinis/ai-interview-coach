package com.realproject.aicoach.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.refresh-token")
public record RefreshTokenProperties(long expirationSeconds) {

    public RefreshTokenProperties {
        if (expirationSeconds <= 0) {
            throw new IllegalArgumentException(
                    "Refresh token expiration must be greater than 0");
        }
    }
}
