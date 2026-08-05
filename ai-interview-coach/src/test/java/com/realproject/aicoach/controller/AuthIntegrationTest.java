package com.realproject.aicoach.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.realproject.aicoach.auth.entity.UserAccount;
import com.realproject.aicoach.auth.mapper.UserAccountMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DirtiesContext
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserAccountMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registersLogsInAndReadsCurrentUser() throws Exception {
        String username = "auth_" + Math.abs(System.nanoTime() % 1_000_000_000L);
        String email = username + "@example.com";

        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("""
                                {
                                  "username":"%s",
                                  "email":"%s",
                                  "password":"password123"
                                }
                                """.formatted(username, email)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value(username));

        UserAccount persisted = userMapper.findByUsername(username);
        assertNotNull(persisted);
        assertNotNull(persisted.getPasswordHash());
        assertTrue(passwordEncoder.matches("password123", persisted.getPasswordHash()));

        String loginBody = mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("""
                                {"username":"%s","password":"password123"}
                                """.formatted(username)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn().getResponse().getContentAsString();
        JsonNode login = objectMapper.readTree(loginBody);
        String token = login.get("accessToken").asText();

        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.email").value(email));
    }

    @Test
    void updatesEmailAndChangesPasswordEndToEnd() throws Exception {
        String username = "profile_" + Math.abs(System.nanoTime() % 1_000_000_000L);
        String email = username + "@example.com";
        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("""
                                {
                                  "username":"%s",
                                  "email":"%s",
                                  "password":"password123"
                                }
                                """.formatted(username, email)))
                .andExpect(status().isCreated());

        String token = login(username, "password123", status().isOk());
        String updatedEmail = "updated_" + email;

        mockMvc.perform(put("/api/auth/me/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"email":"%s"}
                                """.formatted(updatedEmail.toUpperCase())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(updatedEmail));

        mockMvc.perform(put("/api/auth/me/password")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {
                                  "currentPassword":"password123",
                                  "newPassword":"new-password123"
                                }
                                """))
                .andExpect(status().isNoContent());

        login(username, "password123", status().isUnauthorized());
        String newToken = login(username, "new-password123", status().isOk());

        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + newToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(updatedEmail));
    }

    private String login(
            String username,
            String password,
            org.springframework.test.web.servlet.ResultMatcher expectedStatus)
            throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("""
                                {"username":"%s","password":"%s"}
                                """.formatted(username, password)))
                .andExpect(expectedStatus)
                .andReturn().getResponse().getContentAsString();
        JsonNode response = objectMapper.readTree(body);
        return response.has("accessToken")
                ? response.get("accessToken").asText()
                : null;
    }
}
