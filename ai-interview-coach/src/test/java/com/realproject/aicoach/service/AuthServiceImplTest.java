package com.realproject.aicoach.service;

import com.realproject.aicoach.auth.dto.LoginRequest;
import com.realproject.aicoach.auth.dto.LoginResponse;
import com.realproject.aicoach.auth.dto.RegisterRequest;
import com.realproject.aicoach.auth.dto.ChangePasswordRequest;
import com.realproject.aicoach.auth.dto.UpdateProfileRequest;
import com.realproject.aicoach.auth.dto.RefreshTokenRequest;
import com.realproject.aicoach.auth.dto.UserResponse;
import com.realproject.aicoach.auth.entity.UserAccount;
import com.realproject.aicoach.auth.exception.AuthErrorCode;
import com.realproject.aicoach.auth.exception.AuthException;
import com.realproject.aicoach.auth.mapper.UserAccountMapper;
import com.realproject.aicoach.auth.security.JwtService;
import com.realproject.aicoach.auth.service.RefreshTokenService;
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
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.anyString;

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

        UserResponse response = new AuthServiceImpl(
                mapper, encoder, jwtService, mock(RefreshTokenService.class))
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
        RefreshTokenService refreshTokenService = mock(RefreshTokenService.class);
        when(refreshTokenService.issue(1L)).thenReturn(
                new RefreshTokenService.IssuedRefreshToken(
                        "refresh-token", 2592000));

        LoginResponse response = new AuthServiceImpl(
                mapper, encoder, jwtService, refreshTokenService)
                .login(new LoginRequest("serein", "password123"));

        assertEquals("Bearer", response.tokenType());
        assertEquals("signed.jwt.token", response.accessToken());
        assertEquals(7200, response.expiresIn());
        assertEquals("refresh-token", response.refreshToken());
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

    @Test
    void updatesAndNormalizesCurrentUserEmail() {
        UserAccountMapper mapper = mock(UserAccountMapper.class);
        UserAccount current = user();
        when(mapper.findById(1L)).thenReturn(current);
        when(mapper.updateEmail(1L, "new@example.com")).thenAnswer(invocation -> {
            current.setEmail(invocation.getArgument(1));
            return 1;
        });

        UserResponse response = service(mapper).updateProfile(
                1L, new UpdateProfileRequest("  NEW@EXAMPLE.COM "));

        assertEquals("new@example.com", response.email());
        verify(mapper).updateEmail(1L, "new@example.com");
    }

    @Test
    void rejectsEmailOwnedByAnotherUser() {
        UserAccountMapper mapper = mock(UserAccountMapper.class);
        UserAccount owner = user();
        owner.setId(2L);
        when(mapper.findById(1L)).thenReturn(user());
        when(mapper.findByEmail("taken@example.com")).thenReturn(owner);

        AuthException exception = assertThrows(AuthException.class,
                () -> service(mapper).updateProfile(
                        1L, new UpdateProfileRequest("taken@example.com")));

        assertEquals(AuthErrorCode.EMAIL_ALREADY_EXISTS, exception.getCode());
        verify(mapper, never()).updateEmail(org.mockito.ArgumentMatchers.anyLong(), anyString());
    }

    @Test
    void changesPasswordAfterVerifyingCurrentPassword() {
        UserAccountMapper mapper = mock(UserAccountMapper.class);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        UserAccount current = user();
        current.setPasswordHash(encoder.encode("password123"));
        when(mapper.findById(1L)).thenReturn(current);
        when(mapper.updatePasswordHash(org.mockito.ArgumentMatchers.eq(1L), anyString()))
                .thenReturn(1);

        new AuthServiceImpl(mapper, encoder, mock(JwtService.class),
                mock(RefreshTokenService.class))
                .changePassword(1L,
                        new ChangePasswordRequest("password123", "new-password123"));

        ArgumentCaptor<String> hashCaptor = ArgumentCaptor.forClass(String.class);
        verify(mapper).updatePasswordHash(org.mockito.ArgumentMatchers.eq(1L), hashCaptor.capture());
        assertTrue(encoder.matches("new-password123", hashCaptor.getValue()));
    }

    @Test
    void rejectsInvalidCurrentPassword() {
        UserAccountMapper mapper = mock(UserAccountMapper.class);
        UserAccount current = user();
        current.setPasswordHash(new BCryptPasswordEncoder().encode("password123"));
        when(mapper.findById(1L)).thenReturn(current);

        AuthException exception = assertThrows(AuthException.class,
                () -> service(mapper).changePassword(1L,
                        new ChangePasswordRequest("wrong-password", "new-password123")));

        assertEquals(AuthErrorCode.CURRENT_PASSWORD_INVALID, exception.getCode());
        verify(mapper, never()).updatePasswordHash(
                org.mockito.ArgumentMatchers.anyLong(), anyString());
    }

    @Test
    void rejectsReusingCurrentPassword() {
        UserAccountMapper mapper = mock(UserAccountMapper.class);
        UserAccount current = user();
        current.setPasswordHash(new BCryptPasswordEncoder().encode("password123"));
        when(mapper.findById(1L)).thenReturn(current);

        AuthException exception = assertThrows(AuthException.class,
                () -> service(mapper).changePassword(1L,
                        new ChangePasswordRequest("password123", "password123")));

        assertEquals(AuthErrorCode.NEW_PASSWORD_MUST_DIFFER, exception.getCode());
    }

    @Test
    void rotatesRefreshTokenAndIssuesNewAccessToken() {
        UserAccountMapper mapper = mock(UserAccountMapper.class);
        UserAccount current = user();
        when(mapper.findById(1L)).thenReturn(current);
        JwtService jwtService = mock(JwtService.class);
        when(jwtService.generate(current)).thenReturn("new-access-token");
        when(jwtService.expirationSeconds()).thenReturn(900L);
        RefreshTokenService refreshTokenService = mock(RefreshTokenService.class);
        when(refreshTokenService.rotate("old-refresh-token")).thenReturn(
                new RefreshTokenService.RotatedRefreshToken(
                        1L, "new-refresh-token", 2592000));

        com.realproject.aicoach.auth.dto.TokenResponse response =
                new AuthServiceImpl(mapper, new BCryptPasswordEncoder(),
                        jwtService, refreshTokenService)
                        .refresh(new RefreshTokenRequest("old-refresh-token"));

        assertEquals("new-access-token", response.accessToken());
        assertEquals("new-refresh-token", response.refreshToken());
    }

    @Test
    void changingPasswordRevokesAllRefreshTokens() {
        UserAccountMapper mapper = mock(UserAccountMapper.class);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        UserAccount current = user();
        current.setPasswordHash(encoder.encode("password123"));
        when(mapper.findById(1L)).thenReturn(current);
        when(mapper.updatePasswordHash(
                org.mockito.ArgumentMatchers.eq(1L), anyString()))
                .thenReturn(1);
        RefreshTokenService refreshTokenService = mock(RefreshTokenService.class);

        new AuthServiceImpl(mapper, encoder, mock(JwtService.class),
                refreshTokenService).changePassword(1L,
                new ChangePasswordRequest("password123", "new-password123"));

        verify(refreshTokenService).revokeAll(1L);
    }

    private static AuthServiceImpl service(UserAccountMapper mapper) {
        return new AuthServiceImpl(
                mapper, new BCryptPasswordEncoder(), mock(JwtService.class),
                mock(RefreshTokenService.class));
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
