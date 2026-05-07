package com.frontreact.dto;

import java.time.LocalDateTime;

public record ClimateEventStateResponse(
    String eventKey,
    String label,
    boolean isActive,
    LocalDateTime updatedAt
) {}
