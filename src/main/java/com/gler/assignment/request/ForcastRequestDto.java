package com.gler.assignment.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class ForcastRequestDto {

    @NotNull(message = "Date is required")
    private LocalDate date;

    @NotNull(message = "addTemperature is required")
    private Boolean addTemperature;

    @NotNull(message = "addHumidity is required")
    private Boolean addHumidity;

    @NotNull(message = "addWindSpeed is required")
    private Boolean addWindSpeed;

    public ForcastRequestDto() {}

    public ForcastRequestDto(LocalDate date, Boolean addTemperature, Boolean addHumidity, Boolean addWindSpeed) {
        this.date = date;
        this.addTemperature = addTemperature;
        this.addHumidity = addHumidity;
        this.addWindSpeed = addWindSpeed;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Boolean getAddTemperature() {
        return addTemperature;
    }

    public void setAddTemperature(Boolean addTemperature) {
        this.addTemperature = addTemperature;
    }

    public Boolean getAddHumidity() {
        return addHumidity;
    }

    public void setAddHumidity(Boolean addHumidity) {
        this.addHumidity = addHumidity;
    }

    public Boolean getAddWindSpeed() {
        return addWindSpeed;
    }

    public void setAddWindSpeed(Boolean addWindSpeed) {
        this.addWindSpeed = addWindSpeed;
    }
}
