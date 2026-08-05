package com.realproject.aicoach.auth.service;

public interface RefreshTokenService {

    IssuedRefreshToken issue(Long userId);

    RotatedRefreshToken rotate(String rawToken);

    void revoke(String rawToken);

    void revokeAll(Long userId);

    record IssuedRefreshToken(String token, long expiresIn) {
    }

    record RotatedRefreshToken(Long userId, String token, long expiresIn) {
    }
}
