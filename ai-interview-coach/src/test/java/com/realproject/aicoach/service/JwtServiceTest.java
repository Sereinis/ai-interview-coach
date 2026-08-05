package com.realproject.aicoach.service;

import com.realproject.aicoach.auth.config.JwtProperties;
import com.realproject.aicoach.auth.entity.UserAccount;
import com.realproject.aicoach.auth.security.AuthenticatedUser;
import com.realproject.aicoach.auth.security.JwtService;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    @Test
    void generatesAndParsesSignedToken() {
        JwtService service = service(3600);
        UserAccount user = UserAccount.builder()
                .id(8L).username("serein").role("USER").build();

        AuthenticatedUser authenticated = service.parse(service.generate(user));

        assertEquals(8L, authenticated.id());
        assertEquals("serein", authenticated.username());
        assertEquals("USER", authenticated.role());
    }

    @Test
    void rejectsTokenSignedWithAnotherSecret() {
        String token = service(3600).generate(UserAccount.builder()
                .id(8L).username("serein").role("USER").build());
        JwtService otherService = new JwtService(new JwtProperties(
                "another-test-secret-that-is-at-least-32-bytes", 3600));

        assertThrows(JwtException.class, () -> otherService.parse(token));
    }

    private static JwtService service(long expirationSeconds) {
        return new JwtService(new JwtProperties(
                "test-secret-that-is-at-least-32-bytes-long", expirationSeconds));
    }
}
