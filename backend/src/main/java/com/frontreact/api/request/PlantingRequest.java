package com.frontreact.api.request;

import com.frontreact.domain.enums.PlantingStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;


public record PlantingRequest(
    @NotNull String userId,
    @NotNull String greenhouseId,
    @NotNull String cropId,
    @NotNull LocalDateTime plantedAt,
    LocalDateTime finishedAt,
    @NotNull PlantingStatus status
) {
}
