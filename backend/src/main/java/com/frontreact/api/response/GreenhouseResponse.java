package com.frontreact.api.response;

import com.frontreact.domain.enums.GreenhouseStatus;

import java.time.LocalDateTime;
import java.util.List;


public record GreenhouseResponse(
    String id,
    String userId,
    String name,
    String location,
    GreenhouseStatus status,
    List<String> sensorIds,
    List<String> sensorNames,
    List<String> actuatorIds,
    List<String> actuatorNames,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
