package com.frontreact.dto;

import java.time.LocalDateTime;

public record ActuatorStateResponse(
    String actuatorKey,
    String label,
    boolean isActive,
    LocalDateTime updatedAt
) {}
