package com.realproject.aicoach.auth.controller;

import com.realproject.aicoach.auth.dto.ChangePasswordRequest;
import com.realproject.aicoach.auth.dto.LoginRequest;
import com.realproject.aicoach.auth.dto.LoginResponse;
import com.realproject.aicoach.auth.dto.RegisterRequest;
import com.realproject.aicoach.auth.dto.RefreshTokenRequest;
import com.realproject.aicoach.auth.dto.TokenResponse;
import com.realproject.aicoach.auth.dto.UserResponse;
import com.realproject.aicoach.auth.dto.UpdateProfileRequest;
import com.realproject.aicoach.auth.security.AuthenticatedUser;
import com.realproject.aicoach.auth.service.AuthService;
import com.realproject.aicoach.common.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证与账户", description = "注册、登录、刷新令牌、退出和账户安全管理")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "注册用户", description = "创建普通用户，密码使用 BCrypt 哈希保存")
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "返回 JWT Access Token 和可轮换的 Refresh Token")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    @Operation(summary = "刷新双令牌", description = "Refresh Token 单次使用，成功后必须保存返回的新令牌")
    public TokenResponse refresh(
            @Valid @RequestBody RefreshTokenRequest request) {
        return authService.refresh(request);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "退出当前刷新会话", description = "撤销指定 Refresh Token，接口幂等")
    public void logout(@Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(request);
    }

    @GetMapping("/me")
    @Operation(summary = "查询当前用户")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    public UserResponse me(@AuthenticationPrincipal AuthenticatedUser user) {
        return authService.findCurrentUser(user.id());
    }

    @PutMapping("/me/profile")
    @Operation(summary = "修改当前用户邮箱")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    public UserResponse updateProfile(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody UpdateProfileRequest request) {
        return authService.updateProfile(user.id(), request);
    }

    @PutMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "修改当前用户密码", description = "验证当前密码并撤销该用户全部 Refresh Token")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    public void changePassword(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(user.id(), request);
    }
}
