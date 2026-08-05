package com.realproject.aicoach.auth.service.impl;

import com.realproject.aicoach.auth.config.RefreshTokenProperties;
import com.realproject.aicoach.auth.entity.RefreshToken;
import com.realproject.aicoach.auth.exception.AuthErrorCode;
import com.realproject.aicoach.auth.exception.AuthException;
import com.realproject.aicoach.auth.mapper.RefreshTokenMapper;
import com.realproject.aicoach.auth.service.RefreshTokenService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private static final int TOKEN_BYTES = 32;

    private final RefreshTokenMapper mapper;
    private final RefreshTokenProperties properties;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenServiceImpl(RefreshTokenMapper mapper,
                                   RefreshTokenProperties properties) {
        this.mapper = mapper;
        this.properties = properties;
    }

    @Override
    @Transactional
    public IssuedRefreshToken issue(Long userId) {
        String rawToken = generateToken();
        mapper.insertAndReturn(RefreshToken.builder()
                .userId(userId)
                .tokenHash(hash(rawToken))
                .expiresAt(LocalDateTime.now()
                        .plusSeconds(properties.expirationSeconds()))
                .build());
        return new IssuedRefreshToken(
                rawToken, properties.expirationSeconds());
    }

    @Override
    @Transactional(noRollbackFor = AuthException.class)
    public RotatedRefreshToken rotate(String rawToken) {
        RefreshToken current = mapper.findByHashForUpdate(hash(rawToken));
        if (current == null) {
            throw unauthorized(AuthErrorCode.INVALID_REFRESH_TOKEN,
                    "Refresh token is invalid");
        }
        if (current.getRevokedAt() != null) {
            if (current.getReplacedByTokenId() != null) {
                mapper.revokeAllActiveByUserId(current.getUserId());
                throw unauthorized(AuthErrorCode.REFRESH_TOKEN_REUSED,
                        "Refresh token reuse detected");
            }
            throw unauthorized(AuthErrorCode.INVALID_REFRESH_TOKEN,
                    "Refresh token is invalid");
        }
        if (!current.getExpiresAt().isAfter(LocalDateTime.now())) {
            mapper.revokeByHash(current.getTokenHash());
            throw unauthorized(AuthErrorCode.REFRESH_TOKEN_EXPIRED,
                    "Refresh token has expired");
        }

        String replacementRaw = generateToken();
        RefreshToken replacement = mapper.insertAndReturn(RefreshToken.builder()
                .userId(current.getUserId())
                .tokenHash(hash(replacementRaw))
                .expiresAt(LocalDateTime.now()
                        .plusSeconds(properties.expirationSeconds()))
                .build());
        if (mapper.revokeAndReplace(current.getId(), replacement.getId()) == 0) {
            throw unauthorized(AuthErrorCode.INVALID_REFRESH_TOKEN,
                    "Refresh token is invalid");
        }
        return new RotatedRefreshToken(
                current.getUserId(), replacementRaw,
                properties.expirationSeconds());
    }

    @Override
    @Transactional
    public void revoke(String rawToken) {
        mapper.revokeByHash(hash(rawToken));
    }

    @Override
    @Transactional
    public void revokeAll(Long userId) {
        mapper.revokeAllActiveByUserId(userId);
    }

    private String generateToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private AuthException unauthorized(AuthErrorCode code, String message) {
        return new AuthException(code, HttpStatus.UNAUTHORIZED, message);
    }
}
