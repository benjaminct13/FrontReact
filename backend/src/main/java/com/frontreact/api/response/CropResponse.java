package com.frontreact.api.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;


public record CropResponse(
    String id,
    String userId,
    String name,
    BigDecimal minTemperature,
    BigDecimal maxTemperature,
    BigDecimal minHumidity,
    BigDecimal maxHumidity,
    BigDecimal minSoilMoisture,
    BigDecimal maxSoilMoisture,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
