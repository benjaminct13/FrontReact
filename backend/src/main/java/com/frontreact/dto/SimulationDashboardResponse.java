package com.frontreact.dto;

import java.time.LocalDateTime;

public record SimulationDashboardResponse(
    String sessionId,
    long activeActuatorCount,
    long activeClimateEventCount,
    String greenhouseName,
    String selectedCropName,
    LocalDateTime lastUpdatedAt
) {}
