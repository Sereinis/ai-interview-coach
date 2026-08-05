package com.realproject.aicoach.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DirtiesContext
class KnowledgeUserIsolationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void isolatesKnowledgeDocumentsBetweenUsers() throws Exception {
        String suffix = Long.toString(Math.abs(System.nanoTime() % 1_000_000_000L));
        String tokenA = registerAndLogin("ka_" + suffix);
        String tokenB = registerAndLogin("kb_" + suffix);

        long documentA = createDocument(tokenA, "用户 A 的 Java 笔记");
        long documentB = createDocument(tokenB, "用户 B 的 Spring 笔记");

        mockMvc.perform(get("/api/knowledge/documents")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(documentA))
                .andExpect(jsonPath("$[0].title").value("用户 A 的 Java 笔记"));

        mockMvc.perform(get("/api/knowledge/documents")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenB)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(documentB))
                .andExpect(jsonPath("$[0].title").value("用户 B 的 Spring 笔记"));

        assertDocumentNotFound(get("/api/knowledge/documents/{id}", documentB)
                .header(HttpHeaders.AUTHORIZATION, bearer(tokenA)));

        assertDocumentNotFound(get("/api/knowledge/documents/{id}/chunks", documentB)
                .header(HttpHeaders.AUTHORIZATION, bearer(tokenA)));

        assertDocumentNotFound(put("/api/knowledge/documents/{id}", documentB)
                .header(HttpHeaders.AUTHORIZATION, bearer(tokenA))
                .contentType("application/json")
                .content("""
                        {
                          "title":"越权修改",
                          "sourceType":"TEXT",
                          "fileName":"forbidden.txt",
                          "status":"READY"
                        }
                        """));

        assertDocumentNotFound(delete("/api/knowledge/documents/{id}", documentB)
                .header(HttpHeaders.AUTHORIZATION, bearer(tokenA)));

        mockMvc.perform(get("/api/knowledge/documents/{id}", documentB)
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenB)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("用户 B 的 Spring 笔记"));
    }

    @Test
    void rejectsKnowledgeAndRagRequestsWithoutToken() throws Exception {
        mockMvc.perform(get("/api/knowledge/documents"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTHENTICATION_REQUIRED"));

        mockMvc.perform(post("/api/knowledge/search")
                        .contentType("application/json")
                        .content("""
                                {"query":"Spring Boot","topK":3,"minScore":0.55}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTHENTICATION_REQUIRED"));

        mockMvc.perform(post("/api/rag/chat")
                        .contentType("application/json")
                        .content("""
                                {"question":"什么是 Spring Boot？","topK":3,"minScore":0.55}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTHENTICATION_REQUIRED"));
    }

    private void assertDocumentNotFound(
            org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request)
            throws Exception {
        mockMvc.perform(request)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("DOCUMENT_NOT_FOUND"));
    }

    private String registerAndLogin(String username) throws Exception {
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

        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("""
                                {"username":"%s","password":"password123"}
                                """.formatted(username)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("accessToken").asText();
    }

    private long createDocument(String token, String title) throws Exception {
        String body = mockMvc.perform(post("/api/knowledge/documents")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType("application/json")
                        .content("""
                                {
                                  "title":"%s",
                                  "sourceType":"TEXT",
                                  "fileName":"notes.txt"
                                }
                                """.formatted(title)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value(title))
                .andReturn().getResponse().getContentAsString();
        JsonNode response = objectMapper.readTree(body);
        return response.get("id").asLong();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
