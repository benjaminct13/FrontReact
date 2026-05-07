package com.frontreact.api.response;

import com.frontreact.domain.enums.PlantingStatus;

import java.time.LocalDateTime;


public record PlantingResponse(
    String id,
    String userId,
    String greenhouseId,
    String greenhouseName,
    String cropId,
    String cropName,
    LocalDateTime plantedAt,
    LocalDateTime finishedAt,
    PlantingStatus status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
