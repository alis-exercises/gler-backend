package com.gler.assignment.service;

import com.gler.assignment.dto.OpenMeteoResponse;
import com.gler.assignment.entity.Forecast;
import com.gler.assignment.repository.ForcastRepository;
import com.gler.assignment.request.ForcastRequestDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ForcastServiceTest {

    @Mock
    private ForcastRepository forcastRepository;

    @Mock
    private ForcastRestServiceClient restServiceClient;

    @InjectMocks
    private ForcastService forcastService;

    @Test
    void findByDate_returnsRepositoryResult() {
        LocalDate date = LocalDate.of(2026, 6, 12);
        Forecast forecast = new Forecast(date, 21.0, 70, 10.5);
        when(forcastRepository.findByDate(date)).thenReturn(Optional.of(forecast));

        Optional<Forecast> result = forcastService.findByDate(date);

        assertEquals(Optional.of(forecast), result);
    }

    @Test
    void fetchWeatherData_aggregatesOnlyRequestedDate() {
        LocalDate date = LocalDate.of(2026, 6, 12);
        when(restServiceClient.fetchWeatherData(date)).thenReturn(buildResponse(
                List.of("2026-06-11T23:00", "2026-06-12T00:00", "2026-06-12T12:00"),
                List.of(5.0, 20.5, 25.0),
                List.of(40, 70, 65),
                List.of(2.0, 7.5, 10.2)
        ));

        Forecast result = forcastService.fetchWeatherData(date, new ForcastRequestDto(date, true, true, true));

        assertEquals(date, result.getDate());
        assertEquals(25.0, result.getMaxTemperature());
        assertEquals(70, result.getMaxHumidity());
        assertEquals(10.2, result.getMaxWindSpeed());
    }

    @Test
    void fetchWeatherData_respectsRequestedFields() {
        LocalDate date = LocalDate.of(2026, 6, 12);
        when(restServiceClient.fetchWeatherData(date)).thenReturn(buildResponse(
                List.of("2026-06-12T00:00"),
                List.of(20.5),
                List.of(70),
                List.of(10.2)
        ));

        Forecast result = forcastService.fetchWeatherData(date, new ForcastRequestDto(date, true, false, false));

        assertEquals(20.5, result.getMaxTemperature());
        assertNull(result.getMaxHumidity());
        assertNull(result.getMaxWindSpeed());
    }

    @Test
    void saveForecast_returnsExistingRecordWhenPresent() {
        LocalDate date = LocalDate.of(2026, 6, 12);
        Forecast existing = new Forecast(date, 22.0, 60, 9.0);
        Forecast incoming = new Forecast(date, 21.0, 58, 8.5);
        when(forcastRepository.findByDate(date)).thenReturn(Optional.of(existing));

        Forecast result = forcastService.saveForecast(date, incoming);

        assertSame(existing, result);
        verify(forcastRepository, never()).save(incoming);
    }

    @Test
    void saveForecast_savesWhenNoExistingRecord() {
        LocalDate date = LocalDate.of(2026, 6, 12);
        Forecast incoming = new Forecast(date, 21.0, 58, 8.5);
        when(forcastRepository.findByDate(date)).thenReturn(Optional.empty());
        when(forcastRepository.save(incoming)).thenReturn(incoming);

        Forecast result = forcastService.saveForecast(date, incoming);

        assertSame(incoming, result);
        verify(forcastRepository).save(incoming);
    }

    private OpenMeteoResponse buildResponse(
            List<String> times,
            List<Double> temperatures,
            List<Integer> humidities,
            List<Double> windSpeeds
    ) {
        OpenMeteoResponse.Hourly hourly = new OpenMeteoResponse.Hourly();
        hourly.setTime(times);
        hourly.setTemperature2m(temperatures);
        hourly.setRelativeHumidity2m(humidities);
        hourly.setWindSpeed10m(windSpeeds);

        OpenMeteoResponse response = new OpenMeteoResponse();
        response.setHourly(hourly);
        return response;
    }
}
