package com.frontreact.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public record UpdateSensorUnitRequest(
    @NotBlank String unidad,
    Long expectedVersion,
    LocalDateTime expectedUpdatedAt
) {
}
