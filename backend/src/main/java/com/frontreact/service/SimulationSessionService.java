package com.frontreact.service;

import com.frontreact.domain.ActuatorCatalog;
import com.frontreact.domain.repository.ActuatorCatalogRepository;
import com.frontreact.domain.entity.Crop;
import com.frontreact.domain.entity.Greenhouse;
import com.frontreact.domain.entity.GreenhouseActuator;
import com.frontreact.domain.enums.GreenhouseStatus;
import com.frontreact.domain.repository.GreenhouseActuatorRepository;
import com.frontreact.exception.NotFoundException;
import com.frontreact.dto.SimulationSessionRef;
import com.frontreact.domain.ActuatorState;
import com.frontreact.domain.repository.ActuatorStateRepository;
import com.frontreact.domain.ClimateEventState;
import com.frontreact.domain.repository.ClimateEventStateRepository;
import com.frontreact.domain.SimulationSession;
import com.frontreact.domain.repository.SimulationSessionRepository;
import com.frontreact.domain.SimulationSessionStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class SimulationSessionService {

    private static final List<ClimateEventSeed> CLIMATE_EVENTS = List.of(
        new ClimateEventSeed("VIAJES_SOLARES", "Viajes Solares"),
        new ClimateEventSeed("SEQUIA", "Sequia"),
        new ClimateEventSeed("LLUVIA", "Lluvia"),
        new ClimateEventSeed("VIENTO", "Viento"),
        new ClimateEventSeed("PLAGAS", "Plagas")
    );

    private final AuthenticatedUserResolver userResolver;
    private final DomainValidator domainValidator;
    private final IdProvider idProvider;
    private final SimulationSessionRepository sessionRepository;
    private final GreenhouseActuatorRepository greenhouseActuatorRepository;
    private final ActuatorCatalogRepository actuatorCatalogRepository;
    private final ActuatorStateRepository actuatorStateRepository;
    private final ClimateEventStateRepository climateEventStateRepository;

    public SimulationSessionService(
        AuthenticatedUserResolver userResolver,
        DomainValidator domainValidator,
        IdProvider idProvider,
        SimulationSessionRepository sessionRepository,
        GreenhouseActuatorRepository greenhouseActuatorRepository,
        ActuatorCatalogRepository actuatorCatalogRepository,
        ActuatorStateRepository actuatorStateRepository,
        ClimateEventStateRepository climateEventStateRepository
    ) {
        this.userResolver = userResolver;
        this.domainValidator = domainValidator;
        this.idProvider = idProvider;
        this.sessionRepository = sessionRepository;
        this.greenhouseActuatorRepository = greenhouseActuatorRepository;
        this.actuatorCatalogRepository = actuatorCatalogRepository;
        this.actuatorStateRepository = actuatorStateRepository;
        this.climateEventStateRepository = climateEventStateRepository;
    }

    public SimulationSessionRef startSession(String greenhouseId, String cropId) {
        String userId = userResolver.requireUserId();
        Greenhouse greenhouse = domainValidator.requireGreenhouseOwned(greenhouseId, userId);
        Crop crop = domainValidator.requireCropOwned(cropId, userId);

        if (greenhouse.getStatus() == GreenhouseStatus.INACTIVE || greenhouse.getStatus() == GreenhouseStatus.MAINTENANCE) {
            throw new IllegalArgumentException("Greenhouse is not available for simulation");
        }

        // Allow starting a simulation even if the crop has active plantings; UI filters inactives first.

        SimulationSession saved = createSession(userId, greenhouseId, crop.getId());
        seedActuators(saved.getId(), greenhouseId);
        seedClimateEvents(saved.getId());

        return new SimulationSessionRef(saved.getId(), saved.getGreenhouseId(), saved.getCropId());
    }

    private SimulationSession createSession(String userId, String greenhouseId, String cropId) {
        long nextNumber = idProvider.nextSequence(IdConstants.SEQ_SIMULATION_SESSION);

        SimulationSession session = new SimulationSession();
        session.setId(IdConstants.format(IdConstants.PREF_SIM, nextNumber));
        session.setUserId(userId);
        session.setGreenhouseId(greenhouseId);
        session.setCropId(cropId);
        session.setStartedAt(LocalDateTime.now());
        session.setStatus(SimulationSessionStatus.ACTIVE);

        return sessionRepository.save(session);
    }

    private void seedActuators(String sessionId, String greenhouseId) {
        List<GreenhouseActuator> assignments = greenhouseActuatorRepository.findByGreenhouseId(greenhouseId);
        if (assignments.isEmpty()) {
            return;
        }

        Map<String, ActuatorCatalog> actuatorById = actuatorCatalogRepository.findAll().stream()
            .collect(Collectors.toMap(ActuatorCatalog::getId, item -> item));

        List<String> existingIds = actuatorStateRepository.findAll().stream().map(ActuatorState::getId).toList();
        List<ActuatorState> created = new ArrayList<>();

        for (GreenhouseActuator assignment : assignments) {
            ActuatorCatalog catalog = actuatorById.get(assignment.getActuatorId());
            if (catalog == null) {
                throw new NotFoundException("Actuator not found for assignment: " + assignment.getActuatorId());
            }

            ActuatorState state = new ActuatorState();
            long aseq = idProvider.nextSequence(IdConstants.SEQ_SIMULATION_ACTUATOR_STATE);
            state.setId(IdConstants.format(IdConstants.PREF_SAS, aseq));
            state.setSessionId(sessionId);
            state.setActuatorKey(catalog.getCode());
            state.setLabel(catalog.getName());
            state.setActive(false);
            created.add(state);
        }

        actuatorStateRepository.saveAll(created);
    }

    private void seedClimateEvents(String sessionId) {
        List<String> existingIds = climateEventStateRepository.findAll().stream().map(ClimateEventState::getId).toList();
        List<ClimateEventState> created = new ArrayList<>();

        for (ClimateEventSeed seed : CLIMATE_EVENTS) {
            ClimateEventState state = new ClimateEventState();
            long cseq = idProvider.nextSequence(IdConstants.SEQ_SIMULATION_CLIMATE_EVENT_STATE);
            state.setId(IdConstants.format(IdConstants.PREF_SCS, cseq));
            state.setSessionId(sessionId);
            state.setEventKey(seed.key());
            state.setLabel(seed.label());
            state.setActive(false);
            created.add(state);
        }

        climateEventStateRepository.saveAll(created);
    }

    private record ClimateEventSeed(String key, String label) {}
}
