package com.gler.assignment.controller;

import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WireMockTest(httpPort = 8089)
public class TextReplaceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testReplaceEndpoint_ValidTextGreaterThanTwo() throws Exception {
        mockMvc.perform(get("/api/v1/replace")
                .param("text", "elephant"))
                .andExpect(status().isOk())
                .andExpect(content().string("*lephan$"));
    }

    @Test
    public void testReplaceEndpoint_ValidTextEqualToTwo() throws Exception {
        mockMvc.perform(get("/api/v1/replace")
                .param("text", "ab"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    public void testReplaceEndpoint_InvalidTextLessThanTwo() throws Exception {
        mockMvc.perform(get("/api/v1/replace")
                .param("text", "a"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    public void testReplaceEndpoint_MissingParameter() throws Exception {
        mockMvc.perform(get("/api/v1/replace"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    public void testReplaceEndpoint_EmptyTextParameter() throws Exception {
        mockMvc.perform(get("/api/v1/replace")
                .param("text", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    public void testReplaceEndpoint_SpecialCharacters() throws Exception {
        mockMvc.perform(get("/api/v1/replace")
                .param("text", "abc#20xyz"))
                .andExpect(status().isOk())
                .andExpect(content().string("*bc#20xy$"));
    }

    @Test
    public void testReplaceEndpoint_WithSpaces() throws Exception {
        mockMvc.perform(get("/api/v1/replace")
                .param("text", "My Test Project"))
                .andExpect(status().isOk())
                .andExpect(content().string("*y Test Projec$"));
    }

    @Test
    public void testReplaceEndpoint_LongText() throws Exception {
        mockMvc.perform(get("/api/v1/replace")
                .param("text", "TetingCodeAssignmentProject"))
                .andExpect(status().isOk())
                .andExpect(content().string("*etingCodeAssignmentProjec$"));
    }

    @Test
    public void testReplaceEndpoint_NullText() throws Exception {
        mockMvc.perform(get("/api/v1/replace")
                .param("text", (String) null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
