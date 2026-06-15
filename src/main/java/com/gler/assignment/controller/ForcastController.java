package com.gler.assignment.controller;

import com.gler.assignment.dto.ForcastResponseDto;
import com.gler.assignment.entity.Forecast;
import com.gler.assignment.request.ForcastRequestDto;
import com.gler.assignment.service.ForcastService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1")
public class ForcastController {

    private final ForcastService forcastService;

    public ForcastController(ForcastService forcastService) {
        this.forcastService = forcastService;
    }

    @PostMapping("/forcast")
    public ResponseEntity<ForcastResponseDto> getForecast(
            @RequestBody 
            @Valid 
            ForcastRequestDto request) {

        LocalDate date = request.getDate();

        // Check if forecast already exists in database
        Optional<Forecast> existing = forcastService.findByDate(date);
        if (existing.isPresent()) {
            return ResponseEntity.ok(new ForcastResponseDto(existing.get()));
        }

        // Call external API and extract forecast data outside of database transaction
        Forecast forecast = forcastService.fetchWeatherData(date, request);

        // Save to database (in db transaction)
        Forecast saved = forcastService.saveForecast(date, forecast);

        return ResponseEntity.ok(new ForcastResponseDto(saved));
    }
}
