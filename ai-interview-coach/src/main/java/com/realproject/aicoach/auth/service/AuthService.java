package com.realproject.aicoach.auth.service;

import com.realproject.aicoach.auth.dto.ChangePasswordRequest;
import com.realproject.aicoach.auth.dto.LoginRequest;
import com.realproject.aicoach.auth.dto.LoginResponse;
import com.realproject.aicoach.auth.dto.RegisterRequest;
import com.realproject.aicoach.auth.dto.RefreshTokenRequest;
import com.realproject.aicoach.auth.dto.TokenResponse;
import com.realproject.aicoach.auth.dto.UpdateProfileRequest;
import com.realproject.aicoach.auth.dto.UserResponse;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    TokenResponse refresh(RefreshTokenRequest request);

    void logout(RefreshTokenRequest request);

    UserResponse findCurrentUser(Long userId);

    UserResponse updateProfile(Long userId, UpdateProfileRequest request);

    void changePassword(Long userId, ChangePasswordRequest request);
}
