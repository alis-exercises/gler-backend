package com.gler.assignment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gler.assignment.request.ForcastRequestDto;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WireMockTest(httpPort = 8089)
public class ForcastControllerErrorHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testMissingDateParameter_Returns400BadRequest() throws Exception {
        String json = """
            {
                "addTemperature": true,
                "addHumidity": true,
                "addWindSpeed": true
            }
        """;
        
        mockMvc.perform(post("/api/v1/forcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    public void testMissingAddTemperatureParameter_Returns400BadRequest() throws Exception {
        String json = """
            {
                "date": "2026-06-12",
                "addHumidity": true,
                "addWindSpeed": true
            }
        """;
        
        mockMvc.perform(post("/api/v1/forcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    public void testMissingAddHumidityParameter_Returns400BadRequest() throws Exception {
        String json = """
            {
                "date": "2026-06-12",
                "addTemperature": true,
                "addWindSpeed": true
            }
        """;
        
        mockMvc.perform(post("/api/v1/forcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    public void testMissingAddWindSpeedParameter_Returns400BadRequest() throws Exception {
        String json = """
            {
                "date": "2026-06-12",
                "addTemperature": true,
                "addHumidity": true
            }
        """;
        
        mockMvc.perform(post("/api/v1/forcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    public void testInvalidJSON_Returns400BadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/forcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    public void testEmptyBody_Returns400BadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/forcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content(""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    public void testNullDateValue_Returns400BadRequest() throws Exception {
        String json = """
            {
                "date": null,
                "addTemperature": true,
                "addHumidity": true,
                "addWindSpeed": true
            }
        """;
        
        mockMvc.perform(post("/api/v1/forcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    public void testValidRequest_SuccessfulResponse() throws Exception {
        String mockResponse = "{\"hourly\": {\"time\": [\"2026-06-12T00:00\"], \"temperature_2m\": [20.5], \"relative_humidity_2m\": [70], \"wind_speed_10m\": [10.2]}}";
        stubFor(get(urlPathEqualTo("/v1/forecast"))
                .willReturn(okJson(mockResponse)));

        ForcastRequestDto request = new ForcastRequestDto(
            LocalDate.of(2026, 6, 12),
            true,
            true,
            true
        );
        
        mockMvc.perform(post("/api/v1/forcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value("2026-06-12"))
                .andExpect(jsonPath("$.maxTemperature").exists());
    }
}
