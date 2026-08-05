package com.realproject.aicoach.controller;

import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import com.realproject.aicoach.ai.embedding.controller.EmbeddingController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmbeddingController.class)
@AutoConfigureMockMvc(addFilters = false)
class EmbeddingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmbeddingModel embeddingModel;

    @Test
    void returnsEmbeddingDimensionsAndPreview() throws Exception {
        when(embeddingModel.embed("Spring AI"))
                .thenReturn(new float[]{0.1f, -0.2f, 0.3f});

        mockMvc.perform(get("/api/embedding/test")
                        .param("text", "Spring AI"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.textLength").value(9))
                .andExpect(jsonPath("$.dimensions").value(3))
                .andExpect(jsonPath("$.preview[0]").value(0.1))
                .andExpect(jsonPath("$.preview[2]").value(0.3));
    }
}
