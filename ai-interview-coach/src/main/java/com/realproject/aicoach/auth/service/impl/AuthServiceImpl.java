package com.realproject.aicoach.auth.service.impl;

import com.realproject.aicoach.auth.dto.ChangePasswordRequest;
import com.realproject.aicoach.auth.dto.LoginRequest;
import com.realproject.aicoach.auth.dto.LoginResponse;
import com.realproject.aicoach.auth.dto.RegisterRequest;
import com.realproject.aicoach.auth.dto.RefreshTokenRequest;
import com.realproject.aicoach.auth.dto.TokenResponse;
import com.realproject.aicoach.auth.dto.UpdateProfileRequest;
import com.realproject.aicoach.auth.dto.UserResponse;
import com.realproject.aicoach.auth.entity.UserAccount;
import com.realproject.aicoach.auth.exception.AuthErrorCode;
import com.realproject.aicoach.auth.exception.AuthException;
import com.realproject.aicoach.auth.mapper.UserAccountMapper;
import com.realproject.aicoach.auth.security.JwtService;
import com.realproject.aicoach.auth.service.AuthService;
import com.realproject.aicoach.auth.service.RefreshTokenService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {

    private static final String ACTIVE = "ACTIVE";

    private final UserAccountMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthServiceImpl(UserAccountMapper userMapper,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService,
                           RefreshTokenService refreshTokenService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Override
    public UserResponse register(RegisterRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userMapper.findByUsername(username) != null) {
            throw conflict(AuthErrorCode.USERNAME_ALREADY_EXISTS,
                    "Username already exists");
        }
        if (userMapper.findByEmail(email) != null) {
            throw conflict(AuthErrorCode.EMAIL_ALREADY_EXISTS,
                    "Email already exists");
        }

        UserAccount user = UserAccount.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role("USER")
                .status(ACTIVE)
                .build();
        try {
            return toResponse(userMapper.insertAndReturn(user));
        } catch (DuplicateKeyException exception) {
            if (userMapper.findByEmail(email) != null) {
                throw conflict(AuthErrorCode.EMAIL_ALREADY_EXISTS,
                        "Email already exists");
            }
            throw conflict(AuthErrorCode.USERNAME_ALREADY_EXISTS,
                    "Username already exists");
        }
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        UserAccount user = userMapper.findByUsername(request.username().trim());
        if (user == null || !passwordEncoder.matches(
                request.password(), user.getPasswordHash())) {
            throw new AuthException(AuthErrorCode.INVALID_CREDENTIALS,
                    HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }
        if (!ACTIVE.equals(user.getStatus())) {
            throw new AuthException(AuthErrorCode.USER_DISABLED,
                    HttpStatus.FORBIDDEN, "User account is disabled");
        }
        RefreshTokenService.IssuedRefreshToken refreshToken =
                refreshTokenService.issue(user.getId());
        return new LoginResponse(
                "Bearer", jwtService.generate(user), jwtService.expirationSeconds(),
                refreshToken.token(), refreshToken.expiresIn(), toResponse(user));
    }

    @Override
    public TokenResponse refresh(RefreshTokenRequest request) {
        RefreshTokenService.RotatedRefreshToken refreshToken =
                refreshTokenService.rotate(request.refreshToken());
        UserAccount user = requireActiveUser(refreshToken.userId());
        return new TokenResponse(
                "Bearer", jwtService.generate(user), jwtService.expirationSeconds(),
                refreshToken.token(), refreshToken.expiresIn());
    }

    @Override
    public void logout(RefreshTokenRequest request) {
        refreshTokenService.revoke(request.refreshToken());
    }

    @Override
    public UserResponse findCurrentUser(Long userId) {
        return toResponse(requireUser(userId));
    }

    @Override
    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        requireUser(userId);
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        UserAccount owner = userMapper.findByEmail(email);
        if (owner != null && !owner.getId().equals(userId)) {
            throw conflict(AuthErrorCode.EMAIL_ALREADY_EXISTS,
                    "Email already exists");
        }
        try {
            if (userMapper.updateEmail(userId, email) == 0) {
                throw userNotFound(userId);
            }
        } catch (DuplicateKeyException exception) {
            throw conflict(AuthErrorCode.EMAIL_ALREADY_EXISTS,
                    "Email already exists");
        }
        return toResponse(requireUser(userId));
    }

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        UserAccount user = requireUser(userId);
        if (!passwordEncoder.matches(
                request.currentPassword(), user.getPasswordHash())) {
            throw new AuthException(AuthErrorCode.CURRENT_PASSWORD_INVALID,
                    HttpStatus.BAD_REQUEST, "Current password is invalid");
        }
        if (passwordEncoder.matches(
                request.newPassword(), user.getPasswordHash())) {
            throw new AuthException(AuthErrorCode.NEW_PASSWORD_MUST_DIFFER,
                    HttpStatus.BAD_REQUEST,
                    "New password must be different from current password");
        }
        if (userMapper.updatePasswordHash(
                userId, passwordEncoder.encode(request.newPassword())) == 0) {
            throw userNotFound(userId);
        }
        refreshTokenService.revokeAll(userId);
    }

    private UserResponse toResponse(UserAccount user) {
        return new UserResponse(
                user.getId(), user.getUsername(), user.getEmail(), user.getRole(),
                user.getStatus(), user.getCreatedAt());
    }

    private AuthException conflict(AuthErrorCode code, String message) {
        return new AuthException(code, HttpStatus.CONFLICT, message);
    }

    private UserAccount requireUser(Long userId) {
        UserAccount user = userMapper.findById(userId);
        if (user == null) {
            throw userNotFound(userId);
        }
        return user;
    }

    private UserAccount requireActiveUser(Long userId) {
        UserAccount user = requireUser(userId);
        if (!ACTIVE.equals(user.getStatus())) {
            refreshTokenService.revokeAll(userId);
            throw new AuthException(AuthErrorCode.USER_DISABLED,
                    HttpStatus.FORBIDDEN, "User account is disabled");
        }
        return user;
    }

    private AuthException userNotFound(Long userId) {
        return new AuthException(AuthErrorCode.USER_NOT_FOUND,
                HttpStatus.NOT_FOUND, "User not found: " + userId);
    }
}
