package com.frontreact.api.request;

import com.frontreact.domain.enums.GreenhouseStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;



public record UpdateGreenhouseRequest(
    @NotNull String userId,
    @NotBlank @Size(max = 120) String name,
    @Size(max = 255) String location,
    @NotNull GreenhouseStatus status,
    List<String> sensorIds,
    List<String> actuatorIds
) {
}
