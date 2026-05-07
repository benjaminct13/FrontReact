package com.frontreact.service;

import com.frontreact.domain.entity.Crop;
import com.frontreact.domain.entity.Greenhouse;
import com.frontreact.domain.repository.CropRepository;
import com.frontreact.exception.NotFoundException;
import com.frontreact.dto.SimulationDashboardResponse;
import com.frontreact.domain.repository.ActuatorStateRepository;
import com.frontreact.domain.repository.ClimateEventStateRepository;
import com.frontreact.domain.repository.PlantingRepository;
import com.frontreact.domain.repository.GreenhouseRepository;
import java.util.List;
import com.frontreact.domain.SimulationSession;
import com.frontreact.domain.repository.SimulationSessionRepository;
import com.frontreact.domain.SimulationSessionStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SimulationDashboardService {

    private final AuthenticatedUserResolver userResolver;
    private final SimulationSessionRepository sessionRepository;
    private final ActuatorStateRepository actuatorStateRepository;
    private final ClimateEventStateRepository climateEventStateRepository;
    private final GreenhouseRepository greenhouseRepository;
    private final CropRepository cropRepository;
    private final PlantingRepository plantingRepository;

    public SimulationDashboardService(
        AuthenticatedUserResolver userResolver,
        SimulationSessionRepository sessionRepository,
        ActuatorStateRepository actuatorStateRepository,
        ClimateEventStateRepository climateEventStateRepository,
        GreenhouseRepository greenhouseRepository,
        CropRepository cropRepository,
        PlantingRepository plantingRepository
    ) {
        this.userResolver = userResolver;
        this.sessionRepository = sessionRepository;
        this.actuatorStateRepository = actuatorStateRepository;
        this.climateEventStateRepository = climateEventStateRepository;
        this.greenhouseRepository = greenhouseRepository;
        this.cropRepository = cropRepository;
        this.plantingRepository = plantingRepository;
    }

    @Transactional(readOnly = true)
    public SimulationDashboardResponse getDashboard(String sessionId) {
        SimulationSession session = requireSession(sessionId);
        Greenhouse greenhouse = greenhouseRepository.findById(session.getGreenhouseId())
            .orElseThrow(() -> new NotFoundException("Greenhouse not found"));
        Crop crop = cropRepository.findById(session.getCropId())
            .orElseThrow(() -> new NotFoundException("Crop not found"));

        long activeActuatorCount = actuatorStateRepository.countBySessionIdAndIsActiveTrue(sessionId);
        long activeClimateEventCount = climateEventStateRepository.countBySessionIdAndIsActiveTrue(sessionId);

        return new SimulationDashboardResponse(
            session.getId(),
            activeActuatorCount,
            activeClimateEventCount,
            greenhouse.getName(),
            crop.getName(),
            session.getUpdatedAt()
        );
    }

    public void exitSession(String sessionId) {
        SimulationSession session = requireSession(sessionId);
        session.setStatus(SimulationSessionStatus.FINISHED);
        sessionRepository.save(session);

        // Update related planting(s): mark finished and set status to INACTIVE
        List<com.frontreact.domain.entity.Planting> activePlantings = plantingRepository.findByUserIdAndCropIdAndStatus(
            session.getUserId(), session.getCropId(), com.frontreact.domain.enums.PlantingStatus.ACTIVE
        );

        for (com.frontreact.domain.entity.Planting p : activePlantings) {
            p.setStatus(com.frontreact.domain.enums.PlantingStatus.INACTIVE);
            if (p.getFinishedAt() == null) {
                p.setFinishedAt(java.time.LocalDateTime.now());
            }
        }

        if (!activePlantings.isEmpty()) {
            plantingRepository.saveAll(activePlantings);
        }

        // Set greenhouse back to ACTIVE so it can be used for new simulations
        Greenhouse greenhouse = greenhouseRepository.findById(session.getGreenhouseId())
            .orElseThrow(() -> new NotFoundException("Greenhouse not found"));
        greenhouse.setStatus(com.frontreact.domain.enums.GreenhouseStatus.ACTIVE);
        greenhouseRepository.save(greenhouse);
    }

    private SimulationSession requireSession(String sessionId) {
        String userId = userResolver.requireUserId();
        return sessionRepository.findByIdAndUserId(sessionId, userId)
            .orElseThrow(() -> new NotFoundException("Simulation session not found"));
    }
}
