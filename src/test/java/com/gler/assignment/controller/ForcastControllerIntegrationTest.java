package com.gler.assignment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gler.assignment.request.ForcastRequestDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;

import java.time.LocalDate;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WireMockTest(httpPort = 8089)
public class ForcastControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    public void testGetForecast_SuccessfulResponse() throws Exception {
        LocalDate date = LocalDate.of(2026, 6, 12);
        String mockResponse = "{\"hourly\": {\"time\": [\"2026-06-12T00:00\"], \"temperature_2m\": [20.5], \"relative_humidity_2m\": [70], \"wind_speed_10m\": [10.2]}}";
        stubFor(get(urlPathEqualTo("/v1/forecast"))
                .withQueryParam("current", equalTo("temperature_2m,wind_speed_10m"))
                .withQueryParam("start_date", equalTo(date.toString()))
                .withQueryParam("end_date", equalTo(date.toString()))
                .willReturn(okJson(mockResponse)));

        ForcastRequestDto request = new ForcastRequestDto(
            date,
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

        verify(getRequestedFor(urlPathEqualTo("/v1/forecast"))
                .withQueryParam("current", equalTo("temperature_2m,wind_speed_10m"))
                .withQueryParam("start_date", equalTo(date.toString()))
                .withQueryParam("end_date", equalTo(date.toString())));
    }

    @Test
    public void testGetForecast_OnlyTemperature() throws Exception {
        LocalDate date = LocalDate.of(2026, 6, 13);
        String mockResponse = "{\"hourly\": {\"time\": [\"2026-06-13T00:00\"], \"temperature_2m\": [20.5], \"relative_humidity_2m\": [70], \"wind_speed_10m\": [10.2]}}";
        stubFor(get(urlPathEqualTo("/v1/forecast"))
                .willReturn(okJson(mockResponse)));

        ForcastRequestDto request = new ForcastRequestDto(
            date,
            true,
            false,
            false
        );

        mockMvc.perform(post("/api/v1/forcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value("2026-06-13"))
                .andExpect(jsonPath("$.maxTemperature").value(20.5))
                .andExpect(jsonPath("$.maxHumidity").value((Object) null))
                .andExpect(jsonPath("$.maxWindSpeed").value((Object) null));
    }

    @Test
    public void testGetForecast_EmptyWeatherData() throws Exception {
        LocalDate date = LocalDate.of(2026, 6, 14);
        String mockResponse = "{\"hourly\": {\"time\": [], \"temperature_2m\": [], \"relative_humidity_2m\": [], \"wind_speed_10m\": []}}";
        stubFor(get(urlPathEqualTo("/v1/forecast"))
                .willReturn(okJson(mockResponse)));

        ForcastRequestDto request = new ForcastRequestDto(
            date,
            true,
            true,
            true
        );

        mockMvc.perform(post("/api/v1/forcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value("2026-06-14"));
    }

    @Test
    public void testGetForecast_UpstreamReturns500_MapsToBadGateway() throws Exception {
        LocalDate date = LocalDate.of(2026, 6, 15);
        stubFor(get(urlPathEqualTo("/v1/forecast"))
                .willReturn(aResponse().withStatus(500)));

        ForcastRequestDto request = new ForcastRequestDto(
            date,
            true,
            true,
            true
        );

        mockMvc.perform(post("/api/v1/forcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error").value("Upstream API Unreachable"))
                .andExpect(jsonPath("$.message").value("Connection to the upstream is unreachable"));
    }
}
