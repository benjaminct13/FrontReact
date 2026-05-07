package com.frontreact.dto;

import java.time.LocalDateTime;


public record SensorCatalogResponse(
    String id,
    String codigo,
    String nombre,
    String unidad,
    long version,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
