package com.realproject.aicoach.auth.service.impl;

import com.realproject.aicoach.auth.dto.LoginRequest;
import com.realproject.aicoach.auth.dto.LoginResponse;
import com.realproject.aicoach.auth.dto.RegisterRequest;
import com.realproject.aicoach.auth.dto.UserResponse;
import com.realproject.aicoach.auth.entity.UserAccount;
import com.realproject.aicoach.auth.exception.AuthErrorCode;
import com.realproject.aicoach.auth.exception.AuthException;
import com.realproject.aicoach.auth.mapper.UserAccountMapper;
import com.realproject.aicoach.auth.security.JwtService;
import com.realproject.aicoach.auth.service.AuthService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {

    private static final String ACTIVE = "ACTIVE";

    private final UserAccountMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UserAccountMapper userMapper,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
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
        return new LoginResponse(
                "Bearer", jwtService.generate(user), jwtService.expirationSeconds(),
                toResponse(user));
    }

    @Override
    public UserResponse findCurrentUser(Long userId) {
        UserAccount user = userMapper.findById(userId);
        if (user == null) {
            throw new AuthException(AuthErrorCode.USER_NOT_FOUND,
                    HttpStatus.NOT_FOUND, "User not found: " + userId);
        }
        return toResponse(user);
    }

    private UserResponse toResponse(UserAccount user) {
        return new UserResponse(
                user.getId(), user.getUsername(), user.getEmail(), user.getRole(),
                user.getStatus(), user.getCreatedAt());
    }

    private AuthException conflict(AuthErrorCode code, String message) {
        return new AuthException(code, HttpStatus.CONFLICT, message);
    }
}
