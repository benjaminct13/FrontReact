package com.frontreact.api.controller;

import com.frontreact.dto.ActuatorStateResponse;
import com.frontreact.dto.ClimateEventStateResponse;
import com.frontreact.dto.SimulationCropOption;
import com.frontreact.dto.SimulationDashboardResponse;
import com.frontreact.dto.SimulationEntryResponse;
import com.frontreact.dto.SimulationSessionRef;
import com.frontreact.dto.StartSimulationRequest;
import com.frontreact.dto.ToggleStateRequest;
import com.frontreact.service.ActuatorStateService;
import com.frontreact.service.ClimateEventStateService;
import com.frontreact.service.SimulationDashboardService;
import com.frontreact.service.SimulationEntryService;
import com.frontreact.service.SimulationSessionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/simulation")
public class SimulationController {

    private final SimulationEntryService entryService;
    private final SimulationSessionService sessionService;
    private final ActuatorStateService actuatorStateService;
    private final ClimateEventStateService climateEventStateService;
    private final SimulationDashboardService dashboardService;

    public SimulationController(
        SimulationEntryService entryService,
        SimulationSessionService sessionService,
        ActuatorStateService actuatorStateService,
        ClimateEventStateService climateEventStateService,
        SimulationDashboardService dashboardService
    ) {
        this.entryService = entryService;
        this.sessionService = sessionService;
        this.actuatorStateService = actuatorStateService;
        this.climateEventStateService = climateEventStateService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/entry")
    public SimulationEntryResponse entry(@RequestParam String greenhouseId) {
        return entryService.resolveEntry(greenhouseId);
    }

    @GetMapping("/crops")
    public List<SimulationCropOption> crops() {
        return entryService.listSelectableCrops();
    }

    @PostMapping("/sessions")
    public ResponseEntity<SimulationSessionRef> startSession(@Valid @RequestBody StartSimulationRequest request) {
        SimulationSessionRef session = sessionService.startSession(request.greenhouseId(), request.cropId());
        return ResponseEntity.status(HttpStatus.CREATED).body(session);
    }

    @GetMapping("/{sessionId}/actuators")
    public List<ActuatorStateResponse> listActuators(@PathVariable String sessionId) {
        return actuatorStateService.listStates(sessionId);
    }

    @PatchMapping("/{sessionId}/actuators/{actuatorKey}")
    public ActuatorStateResponse toggleActuator(
        @PathVariable String sessionId,
        @PathVariable String actuatorKey,
        @RequestBody ToggleStateRequest request
    ) {
        return actuatorStateService.toggleState(sessionId, actuatorKey, request.isActive());
    }

    @GetMapping("/{sessionId}/climate-events")
    public List<ClimateEventStateResponse> listClimateEvents(@PathVariable String sessionId) {
        return climateEventStateService.listStates(sessionId);
    }

    @PatchMapping("/{sessionId}/climate-events/{eventKey}")
    public ClimateEventStateResponse toggleClimateEvent(
        @PathVariable String sessionId,
        @PathVariable String eventKey,
        @RequestBody ToggleStateRequest request
    ) {
        return climateEventStateService.toggleState(sessionId, eventKey, request.isActive());
    }

    @GetMapping("/{sessionId}/dashboard")
    public SimulationDashboardResponse dashboard(@PathVariable String sessionId) {
        return dashboardService.getDashboard(sessionId);
    }

    @PostMapping("/{sessionId}/exit")
    public ResponseEntity<Void> exit(@PathVariable String sessionId) {
        dashboardService.exitSession(sessionId);
        return ResponseEntity.noContent().build();
    }
}
