package com.gler.assignment.service;

import com.gler.assignment.dto.OpenMeteoResponse;
import com.gler.assignment.entity.Forecast;
import com.gler.assignment.repository.ForcastRepository;
import com.gler.assignment.request.ForcastRequestDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ForcastService {

    private final ForcastRepository forcastRepository;
    private final ForcastRestServiceClient restServiceClient;

    public ForcastService(ForcastRepository forcastRepository, ForcastRestServiceClient restServiceClient) {
        this.forcastRepository = forcastRepository;
        this.restServiceClient = restServiceClient;
    }

    @Transactional(readOnly = true)
    public Optional<Forecast> findByDate(LocalDate date) {
        return forcastRepository.findByDate(date);
    }

    public Forecast fetchWeatherData(LocalDate date, ForcastRequestDto request) {
        OpenMeteoResponse response = restServiceClient.fetchWeatherData(date);
        Double maxTemperature = null;
        Integer maxHumidity = null;
        Double maxWindSpeed = null;

        if (response != null && response.getHourly() != null) {
            List<String> times = response.getHourly().getTime();
            List<Double> temperatures = response.getHourly().getTemperature2m();
            List<Integer> humidities = response.getHourly().getRelativeHumidity2m();
            List<Double> windSpeeds = response.getHourly().getWindSpeed10m();

            for (int i = 0; i < times.size(); i++) {
                String timeStr = times.get(i);
                if (timeStr.startsWith(date.toString())) {
                    if (request.getAddTemperature() && temperatures != null) {
                        maxTemperature = Math.max(maxTemperature != null ? maxTemperature : temperatures.get(i), temperatures.get(i));
                    }
                    if (request.getAddHumidity() && humidities != null) {
                        maxHumidity = Math.max(maxHumidity != null ? maxHumidity : humidities.get(i), humidities.get(i));
                    }
                    if (request.getAddWindSpeed() && windSpeeds != null) {
                        maxWindSpeed = Math.max(maxWindSpeed != null ? maxWindSpeed : windSpeeds.get(i), windSpeeds.get(i));
                    }
                }
            }
        }

        return new Forecast(date, maxTemperature, maxHumidity, maxWindSpeed);
    }

    @Transactional
    public Forecast saveForecast(LocalDate date, Forecast forecast) {
        // Double-check in case another thread saved it while we were calling the API
        return forcastRepository.findByDate(date)
                .orElseGet(() -> forcastRepository.save(forecast));
    }
}

