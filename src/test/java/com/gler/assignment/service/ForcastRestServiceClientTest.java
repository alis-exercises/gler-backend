package com.gler.assignment.service;

import com.gler.assignment.dto.OpenMeteoResponse;
import com.gler.assignment.exception.UpstreamApiException;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@WireMockTest(httpPort = 8090)
class ForcastRestServiceClientTest {

    @Test
    void fetchWeatherData_returnsParsedResponse() {
        String payload = """
            {
              "hourly": {
                "time": ["2026-06-12T00:00"],
                "temperature_2m": [20.5],
                "relative_humidity_2m": [70],
                "wind_speed_10m": [10.2]
              }
            }
            """;
        LocalDate date = LocalDate.of(2026, 6, 12);
        stubFor(get(urlPathEqualTo("/v1/forecast"))
                .withQueryParam("current", equalTo("temperature_2m,wind_speed_10m"))
                .withQueryParam("start_date", equalTo(date.toString()))
                .withQueryParam("end_date", equalTo(date.toString()))
                .willReturn(okJson(payload)));

        ForcastRestServiceClient client = new ForcastRestServiceClient(
                WebClient.builder().build(),
                "localhost",
                "http",
                8090
        );

        OpenMeteoResponse response = client.fetchWeatherData(date);

        assertNotNull(response);
        assertNotNull(response.getHourly());
        assertEquals(20.5, response.getHourly().getTemperature2m().get(0));
        assertEquals(70, response.getHourly().getRelativeHumidity2m().get(0));
        assertEquals(10.2, response.getHourly().getWindSpeed10m().get(0));
        verify(getRequestedFor(urlPathEqualTo("/v1/forecast"))
                .withQueryParam("current", equalTo("temperature_2m,wind_speed_10m"))
                .withQueryParam("start_date", equalTo(date.toString()))
                .withQueryParam("end_date", equalTo(date.toString())));
    }

    @Test
    void fetchWeatherData_wrapsUpstreamHttpErrors() {
        stubFor(get(urlPathEqualTo("/v1/forecast"))
                .willReturn(aResponse().withStatus(500)));

        ForcastRestServiceClient client = new ForcastRestServiceClient(
                WebClient.builder().build(),
                "localhost",
                "http",
                8090
        );

        UpstreamApiException ex = assertThrows(
                UpstreamApiException.class,
                () -> client.fetchWeatherData(LocalDate.of(2026, 6, 12))
        );

        assertEquals("Upstream API Unreachable: Connection to the upstream is unreachable", ex.getMessage());
    }

    @Test
    void fallback_throwsUpstreamApiException() {
        ForcastRestServiceClient client = new ForcastRestServiceClient(
                WebClient.builder().build(),
                "localhost",
                "http",
                8090
        );

        UpstreamApiException ex = assertThrows(
                UpstreamApiException.class,
                () -> client.fallback(LocalDate.of(2026, 6, 12), new RuntimeException("boom"))
        );

        assertEquals("Upstream API Unreachable: The service is temporarily unavailable", ex.getMessage());
    }
}
