package com.realproject.aicoach.auth.security;

public record AuthenticatedUser(
        Long id,
        String username,
        String role
) {
}
