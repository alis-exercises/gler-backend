package com.gler.assignment.service;

import com.gler.assignment.dto.OpenMeteoResponse;
import com.gler.assignment.exception.UpstreamApiException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDate;

@Service
public class ForcastRestServiceClient {

    private final WebClient webClient;
    private final String apiHost;
    private final String scheme;
    private final int port;

    private static final double LATITUDE = 52.52;
    private static final double LONGITUDE = 13.41;

    public ForcastRestServiceClient(
            WebClient webClient,
            @Value("${openmeteo.api.host}") String apiHost,
            @Value("${openmeteo.api.scheme:https}") String scheme,
            @Value("${openmeteo.api.port:-1}") int port
    ) {
        this.webClient = webClient;
        this.apiHost = apiHost;
        this.scheme = scheme;
        this.port = port;
    }

    @CircuitBreaker(name = "openmeteo-api", fallbackMethod = "fallback")
    public OpenMeteoResponse fetchWeatherData(LocalDate date) {
        try {
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme(scheme)
                            .host(apiHost)
                            .port(port > 0 ? port : -1)
                            .path("/v1/forecast")
                            .queryParam("latitude", LATITUDE)
                            .queryParam("longitude", LONGITUDE)
                            .queryParam("current", "temperature_2m,wind_speed_10m")
                            .queryParam("start_date", date.toString())
                            .queryParam("end_date", date.toString())
                            .queryParam("hourly", "temperature_2m,relative_humidity_2m,wind_speed_10m")
                            .build())
                    .retrieve()
                    .bodyToMono(OpenMeteoResponse.class)
                    .block();
        } catch (WebClientRequestException | WebClientResponseException ex) {
            throw new UpstreamApiException("Upstream API Unreachable: Connection to the upstream is unreachable", ex);
        }
    }

    public OpenMeteoResponse fallback(LocalDate date, Exception ex) {
        throw new UpstreamApiException("Upstream API Unreachable: The service is temporarily unavailable", ex);
    }
}
