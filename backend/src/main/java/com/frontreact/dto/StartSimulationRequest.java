package com.frontreact.dto;

import jakarta.validation.constraints.NotBlank;

public record StartSimulationRequest(
    @NotBlank String greenhouseId,
    @NotBlank String cropId
) {}
