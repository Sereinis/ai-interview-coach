package com.realproject.aicoach.controller;

import com.realproject.aicoach.auth.controller.AuthController;
import com.realproject.aicoach.auth.config.SecurityConfig;
import com.realproject.aicoach.auth.dto.LoginResponse;
import com.realproject.aicoach.auth.dto.UserResponse;
import com.realproject.aicoach.auth.security.AuthenticatedUser;
import com.realproject.aicoach.auth.security.JwtService;
import com.realproject.aicoach.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void registersUser() throws Exception {
        when(authService.register(any())).thenReturn(user());

        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("""
                                {
                                  "username":"serein_01",
                                  "email":"serein@example.com",
                                  "password":"password123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("serein"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void logsInAndReturnsBearerToken() throws Exception {
        when(authService.login(any())).thenReturn(new LoginResponse(
                "Bearer", "signed.jwt.token", 7200,
                "refresh-token", 2592000, user()));

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("""
                                {"username":"serein","password":"password123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.accessToken").value("signed.jwt.token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"));
    }

    @Test
    void returnsCurrentUserFromSecurityPrincipal() throws Exception {
        AuthenticatedUser principal = new AuthenticatedUser(1L, "serein", "USER");
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null, List.of());
        when(authService.findCurrentUser(1L)).thenReturn(user());

        mockMvc.perform(get("/api/auth/me").with(authentication(authentication)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void rejectsCurrentUserRequestWithoutToken() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code")
                        .value("AUTHENTICATION_REQUIRED"));
    }

    @Test
    void rejectsInvalidRegistrationData() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("""
                                {"username":"a","email":"bad","password":"123"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updatesCurrentUserProfile() throws Exception {
        when(authService.updateProfile(org.mockito.ArgumentMatchers.eq(1L), any()))
                .thenReturn(new UserResponse(
                        1L, "serein", "new@example.com", "USER", "ACTIVE", null));

        mockMvc.perform(put("/api/auth/me/profile")
                        .with(authentication(auth()))
                        .contentType("application/json")
                        .content("""
                                {"email":"new@example.com"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("new@example.com"));
    }

    @Test
    void changesCurrentUserPassword() throws Exception {
        mockMvc.perform(put("/api/auth/me/password")
                        .with(authentication(auth()))
                        .contentType("application/json")
                        .content("""
                                {
                                  "currentPassword":"password123",
                                  "newPassword":"new-password123"
                                }
                                """))
                .andExpect(status().isNoContent());

        org.mockito.Mockito.verify(authService)
                .changePassword(org.mockito.ArgumentMatchers.eq(1L), any());
    }

    @Test
    void rejectsProfileUpdateWithoutToken() throws Exception {
        mockMvc.perform(put("/api/auth/me/profile")
                        .contentType("application/json")
                        .content("""
                                {"email":"new@example.com"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    private static UsernamePasswordAuthenticationToken auth() {
        return new UsernamePasswordAuthenticationToken(
                new AuthenticatedUser(1L, "serein", "USER"), null, List.of());
    }

    private static UserResponse user() {
        return new UserResponse(
                1L, "serein", "serein@example.com", "USER", "ACTIVE", null);
    }
}
