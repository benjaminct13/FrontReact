package com.frontreact.dto;

import java.util.List;

public record SimulationGreenhouseView(
    String greenhouseId,
    String name,
    String location,
    String greenhouseStatus,
    List<String> sensors,
    List<String> actuators
) {}
