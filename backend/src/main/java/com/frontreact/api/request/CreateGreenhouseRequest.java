package com.frontreact.api.request;

import com.frontreact.domain.enums.GreenhouseStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;



public record CreateGreenhouseRequest(
    @NotNull String userId,
    @NotBlank @Size(max = 120) String name,
    @Size(max = 255) String location,
    @NotNull GreenhouseStatus status,
    @NotEmpty List<String> sensorIds,
    @NotEmpty List<String> actuatorIds
) {
}
