package com.realproject.aicoach.service;

import com.realproject.aicoach.auth.dto.LoginRequest;
import com.realproject.aicoach.auth.dto.LoginResponse;
import com.realproject.aicoach.auth.dto.RegisterRequest;
import com.realproject.aicoach.auth.dto.UserResponse;
import com.realproject.aicoach.auth.entity.UserAccount;
import com.realproject.aicoach.auth.exception.AuthErrorCode;
import com.realproject.aicoach.auth.exception.AuthException;
import com.realproject.aicoach.auth.mapper.UserAccountMapper;
import com.realproject.aicoach.auth.security.JwtService;
import com.realproject.aicoach.auth.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceImplTest {

    @Test
    void registersUserWithBcryptPassword() {
        UserAccountMapper mapper = mock(UserAccountMapper.class);
        JwtService jwtService = mock(JwtService.class);
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        when(mapper.insertAndReturn(org.mockito.ArgumentMatchers.any()))
                .thenAnswer(invocation -> {
                    UserAccount user = invocation.getArgument(0);
                    user.setId(1L);
                    user.setCreatedAt(LocalDateTime.now());
                    return user;
                });

        UserResponse response = new AuthServiceImpl(mapper, encoder, jwtService)
                .register(new RegisterRequest(
                        "serein_01", "USER@EXAMPLE.COM", "password123"));

        assertEquals("user@example.com", response.email());
        ArgumentCaptor<UserAccount> captor = ArgumentCaptor.forClass(UserAccount.class);
        verify(mapper).insertAndReturn(captor.capture());
        assertNotEquals("password123", captor.getValue().getPasswordHash());
        assertTrue(encoder.matches("password123", captor.getValue().getPasswordHash()));
    }

    @Test
    void rejectsDuplicateUsername() {
        UserAccountMapper mapper = mock(UserAccountMapper.class);
        when(mapper.findByUsername("serein")).thenReturn(user());

        AuthException exception = assertThrows(AuthException.class,
                () -> service(mapper).register(new RegisterRequest(
                        "serein", "new@example.com", "password123")));

        assertEquals(AuthErrorCode.USERNAME_ALREADY_EXISTS, exception.getCode());
    }

    @Test
    void logsInWithCorrectPasswordAndReturnsToken() {
        UserAccountMapper mapper = mock(UserAccountMapper.class);
        JwtService jwtService = mock(JwtService.class);
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        UserAccount user = user();
        user.setPasswordHash(encoder.encode("password123"));
        when(mapper.findByUsername("serein")).thenReturn(user);
        when(jwtService.generate(user)).thenReturn("signed.jwt.token");
        when(jwtService.expirationSeconds()).thenReturn(7200L);

        LoginResponse response = new AuthServiceImpl(mapper, encoder, jwtService)
                .login(new LoginRequest("serein", "password123"));

        assertEquals("Bearer", response.tokenType());
        assertEquals("signed.jwt.token", response.accessToken());
        assertEquals(7200, response.expiresIn());
    }

    @Test
    void rejectsWrongPasswordWithoutRevealingWhichFieldFailed() {
        UserAccountMapper mapper = mock(UserAccountMapper.class);
        UserAccount user = user();
        user.setPasswordHash(new BCryptPasswordEncoder().encode("password123"));
        when(mapper.findByUsername("serein")).thenReturn(user);

        AuthException exception = assertThrows(AuthException.class,
                () -> service(mapper).login(
                        new LoginRequest("serein", "wrong-password")));

        assertEquals(AuthErrorCode.INVALID_CREDENTIALS, exception.getCode());
        assertEquals("Invalid username or password", exception.getMessage());
    }

    private static AuthServiceImpl service(UserAccountMapper mapper) {
        return new AuthServiceImpl(
                mapper, new BCryptPasswordEncoder(), mock(JwtService.class));
    }

    private static UserAccount user() {
        return UserAccount.builder()
                .id(1L)
                .username("serein")
                .email("serein@example.com")
                .role("USER")
                .status("ACTIVE")
                .createdAt(LocalDateTime.now())
                .build();
    }
}
