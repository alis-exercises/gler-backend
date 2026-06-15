package com.gler.assignment.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "forecasts")
public class Forecast {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private LocalDate date;

    @Column(name = "max_temperature")
    private Double maxTemperature;

    @Column(name = "max_humidity")
    private Integer maxHumidity;

    @Column(name = "max_wind_speed")
    private Double maxWindSpeed;

    public Forecast() {}

    public Forecast(LocalDate date, Double maxTemperature, Integer maxHumidity, Double maxWindSpeed) {
        this.date = date;
        this.maxTemperature = maxTemperature;
        this.maxHumidity = maxHumidity;
        this.maxWindSpeed = maxWindSpeed;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
