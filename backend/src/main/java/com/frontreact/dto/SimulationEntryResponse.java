package com.frontreact.dto;

public record SimulationEntryResponse(
    String entryScreen,
    SimulationGreenhouseView greenhouse,
    SimulationSessionRef session
) {}
