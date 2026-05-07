package com.frontreact.api.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;


public record UpdateCropRequest(
    @NotNull String userId,
    @NotBlank @Size(max = 120) String name,
    @NotNull @DecimalMin("-100.0") @DecimalMax("100.0") BigDecimal minTemperature,
    @NotNull @DecimalMin("-100.0") @DecimalMax("100.0") BigDecimal maxTemperature,
    @NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal minHumidity,
    @NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal maxHumidity,
    @NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal minSoilMoisture,
    @NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal maxSoilMoisture
) {
}
