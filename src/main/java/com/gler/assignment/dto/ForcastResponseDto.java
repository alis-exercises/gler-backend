package com.gler.assignment.dto;

import com.gler.assignment.entity.Forecast;
import java.time.LocalDate;

public class ForcastResponseDto {

    private LocalDate date;
    private Double maxTemperature;
    private Integer maxHumidity;
    private Double maxWindSpeed;

    public ForcastResponseDto() {}

    public ForcastResponseDto(Forecast forecast) {
        this.date = forecast.getDate();
        this.maxTemperature = forecast.getMaxTemperature();
        this.maxHumidity = forecast.getMaxHumidity();
        this.maxWindSpeed = forecast.getMaxWindSpeed();
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Double getMaxTemperature() {
        return maxTemperature;
    }

    public void setMaxTemperature(Double maxTemperature) {
        this.maxTemperature = maxTemperature;
    }

    public Integer getMaxHumidity() {
        return maxHumidity;
    }

    public void setMaxHumidity(Integer maxHumidity) {
        this.maxHumidity = maxHumidity;
    }

    public Double getMaxWindSpeed() {
        return maxWindSpeed;
    }

    public void setMaxWindSpeed(Double maxWindSpeed) {
        this.maxWindSpeed = maxWindSpeed;
    }
}
