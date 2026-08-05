package com.realproject.aicoach.service;

import com.realproject.aicoach.auth.config.RefreshTokenProperties;
import com.realproject.aicoach.auth.entity.RefreshToken;
import com.realproject.aicoach.auth.exception.AuthErrorCode;
import com.realproject.aicoach.auth.exception.AuthException;
import com.realproject.aicoach.auth.mapper.RefreshTokenMapper;
import com.realproject.aicoach.auth.service.RefreshTokenService;
import com.realproject.aicoach.auth.service.impl.RefreshTokenServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RefreshTokenServiceImplTest {

    @Test
    void storesOnlyHashWhenIssuingToken() {
        RefreshTokenMapper mapper = mock(RefreshTokenMapper.class);
        when(mapper.insertAndReturn(any())).thenAnswer(invocation -> {
            RefreshToken token = invocation.getArgument(0);
            token.setId(1L);
            return token;
        });

        RefreshTokenService.IssuedRefreshToken issued = service(mapper).issue(7L);

        ArgumentCaptor<RefreshToken> captor =
                ArgumentCaptor.forClass(RefreshToken.class);
        verify(mapper).insertAndReturn(captor.capture());
        assertEquals(64, captor.getValue().getTokenHash().length());
        assertNotEquals(issued.token(), captor.getValue().getTokenHash());
        assertEquals(3600, issued.expiresIn());
    }

    @Test
    void rotatesValidTokenAndRevokesPreviousRecord() {
        RefreshTokenMapper mapper = mock(RefreshTokenMapper.class);
        RefreshToken current = RefreshToken.builder()
                .id(1L)
                .userId(7L)
                .expiresAt(LocalDateTime.now().plusHours(1))
                .build();
        when(mapper.findByHashForUpdate(any())).thenReturn(current);
        when(mapper.insertAndReturn(any())).thenAnswer(invocation -> {
            RefreshToken token = invocation.getArgument(0);
            token.setId(2L);
            return token;
        });
        when(mapper.revokeAndReplace(1L, 2L)).thenReturn(1);

        RefreshTokenService.RotatedRefreshToken rotated =
                service(mapper).rotate("old-refresh-token");

        assertEquals(7L, rotated.userId());
        assertNotEquals("old-refresh-token", rotated.token());
        verify(mapper).revokeAndReplace(1L, 2L);
    }

    @Test
    void detectsReuseAndRevokesAllUserSessions() {
        RefreshTokenMapper mapper = mock(RefreshTokenMapper.class);
        when(mapper.findByHashForUpdate(any())).thenReturn(RefreshToken.builder()
                .id(1L)
                .userId(7L)
                .expiresAt(LocalDateTime.now().plusHours(1))
                .revokedAt(LocalDateTime.now())
                .replacedByTokenId(2L)
                .build());

        AuthException exception = assertThrows(AuthException.class,
                () -> service(mapper).rotate("already-used-token"));

        assertEquals(AuthErrorCode.REFRESH_TOKEN_REUSED, exception.getCode());
        verify(mapper).revokeAllActiveByUserId(7L);
    }

    @Test
    void rejectsExpiredToken() {
        RefreshTokenMapper mapper = mock(RefreshTokenMapper.class);
        RefreshToken expired = RefreshToken.builder()
                .id(1L)
                .userId(7L)
                .tokenHash("hash")
                .expiresAt(LocalDateTime.now().minusSeconds(1))
                .build();
        when(mapper.findByHashForUpdate(any())).thenReturn(expired);

        AuthException exception = assertThrows(AuthException.class,
                () -> service(mapper).rotate("expired-token"));

        assertEquals(AuthErrorCode.REFRESH_TOKEN_EXPIRED, exception.getCode());
        verify(mapper).revokeByHash("hash");
    }

    private RefreshTokenServiceImpl service(RefreshTokenMapper mapper) {
        return new RefreshTokenServiceImpl(
                mapper, new RefreshTokenProperties(3600));
    }
}
