package com.realproject.aicoach.controller;

import com.realproject.aicoach.ai.chat.ChatService;
import com.realproject.aicoach.ai.chat.controller.ChatController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChatController.class)
@AutoConfigureMockMvc(addFilters = false)
class ChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ChatService chatService;

    @Test
    void returnsModelResponse() throws Exception {
        when(chatService.chat("What is Spring Boot?"))
                .thenReturn("Spring Boot simplifies Spring application development.");

        mockMvc.perform(post("/api/chat")
                        .contentType("application/json")
                        .content("""
                                {"message":"What is Spring Boot?"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content")
                        .value("Spring Boot simplifies Spring application development."));
    }

    @Test
    void rejectsBlankMessage() throws Exception {
        mockMvc.perform(post("/api/chat")
                        .contentType("application/json")
                        .content("""
                                {"message":" "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fieldErrors.message").value("message must not be blank"));
    }
}
