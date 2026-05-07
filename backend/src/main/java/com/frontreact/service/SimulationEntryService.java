package com.frontreact.service;

import com.frontreact.domain.ActuatorCatalog;
import com.frontreact.domain.repository.ActuatorCatalogRepository;
import com.frontreact.domain.entity.Crop;
import com.frontreact.domain.entity.Greenhouse;
import com.frontreact.domain.entity.GreenhouseActuator;
import com.frontreact.domain.entity.GreenhouseSensor;
import com.frontreact.domain.enums.GreenhouseStatus;
import com.frontreact.domain.enums.PlantingStatus;
import com.frontreact.domain.repository.CropRepository;
import com.frontreact.domain.repository.GreenhouseActuatorRepository;
import com.frontreact.domain.repository.GreenhouseSensorRepository;
import com.frontreact.domain.repository.PlantingRepository;
import com.frontreact.domain.SensorCatalog;
import com.frontreact.domain.repository.SensorCatalogRepository;
import com.frontreact.dto.SimulationCropOption;
import com.frontreact.dto.SimulationEntryResponse;
import com.frontreact.dto.SimulationGreenhouseView;
import com.frontreact.dto.SimulationSessionRef;
import com.frontreact.domain.SimulationSession;
import com.frontreact.domain.repository.SimulationSessionRepository;
import com.frontreact.domain.SimulationSessionStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SimulationEntryService {

    private final AuthenticatedUserResolver userResolver;
    private final DomainValidator domainValidator;
    private final GreenhouseSensorRepository greenhouseSensorRepository;
    private final GreenhouseActuatorRepository greenhouseActuatorRepository;
    private final SensorCatalogRepository sensorCatalogRepository;
    private final ActuatorCatalogRepository actuatorCatalogRepository;
    private final SimulationSessionRepository sessionRepository;
    private final CropRepository cropRepository;
    private final PlantingRepository plantingRepository;

    public SimulationEntryService(
        AuthenticatedUserResolver userResolver,
        DomainValidator domainValidator,
        GreenhouseSensorRepository greenhouseSensorRepository,
        GreenhouseActuatorRepository greenhouseActuatorRepository,
        SensorCatalogRepository sensorCatalogRepository,
        ActuatorCatalogRepository actuatorCatalogRepository,
        SimulationSessionRepository sessionRepository,
        CropRepository cropRepository,
        PlantingRepository plantingRepository
    ) {
        this.userResolver = userResolver;
        this.domainValidator = domainValidator;
        this.greenhouseSensorRepository = greenhouseSensorRepository;
        this.greenhouseActuatorRepository = greenhouseActuatorRepository;
        this.sensorCatalogRepository = sensorCatalogRepository;
        this.actuatorCatalogRepository = actuatorCatalogRepository;
        this.sessionRepository = sessionRepository;
        this.cropRepository = cropRepository;
        this.plantingRepository = plantingRepository;
    }

    public SimulationEntryResponse resolveEntry(String greenhouseId) {
        String userId = userResolver.requireUserId();
        Greenhouse greenhouse = domainValidator.requireGreenhouseOwned(greenhouseId, userId);

        if (greenhouse.getStatus() == GreenhouseStatus.ACTIVE) {
            return new SimulationEntryResponse(
                "START_SIMULATOR",
                buildGreenhouseView(greenhouse),
                null
            );
        }

        if (greenhouse.getStatus() == GreenhouseStatus.PRODUCTION) {
            SimulationSessionRef sessionRef = sessionRepository
                .findByUserIdAndGreenhouseIdAndStatus(userId, greenhouseId, SimulationSessionStatus.ACTIVE)
                .map(this::toSessionRef)
                .orElse(null);

            return new SimulationEntryResponse(
                "ACTUATORS",
                buildGreenhouseView(greenhouse),
                sessionRef
            );
        }

        return new SimulationEntryResponse("EMPTY", null, null);
    }

    public List<SimulationCropOption> listSelectableCrops() {
        String userId = userResolver.requireUserId();
        List<Crop> crops = cropRepository.findByUserId(userId);
        Set<String> activeCropIds = plantingRepository
            .findByUserIdAndStatusOrderByCreatedAtDesc(userId, PlantingStatus.ACTIVE)
            .stream()
            .map(com.frontreact.domain.entity.Planting::getCropId)
            .collect(Collectors.toSet());

        return crops.stream()
            .filter(crop -> !activeCropIds.contains(crop.getId()))
            .map(crop -> new SimulationCropOption(crop.getId(), crop.getName(), "INACTIVE"))
            .toList();
    }

    private SimulationGreenhouseView buildGreenhouseView(Greenhouse greenhouse) {
        List<GreenhouseSensor> sensors = greenhouseSensorRepository.findByGreenhouseId(greenhouse.getId());
        List<GreenhouseActuator> actuators = greenhouseActuatorRepository.findByGreenhouseId(greenhouse.getId());

        Map<String, String> sensorNameById = sensorCatalogRepository.findAll().stream()
            .collect(Collectors.toMap(SensorCatalog::getId, SensorCatalog::getName));
        Map<String, String> actuatorNameById = actuatorCatalogRepository.findAll().stream()
            .collect(Collectors.toMap(ActuatorCatalog::getId, ActuatorCatalog::getName));

        List<String> sensorNames = sensors.stream()
            .map(item -> sensorNameById.getOrDefault(item.getSensorId(), item.getSensorId()))
            .toList();
        List<String> actuatorNames = actuators.stream()
            .map(item -> actuatorNameById.getOrDefault(item.getActuatorId(), item.getActuatorId()))
            .toList();

        return new SimulationGreenhouseView(
            greenhouse.getId(),
            greenhouse.getName(),
            greenhouse.getLocation(),
            greenhouse.getStatus().name(),
            sensorNames,
            actuatorNames
        );
    }

    private SimulationSessionRef toSessionRef(SimulationSession session) {
        return new SimulationSessionRef(session.getId(), session.getGreenhouseId(), session.getCropId());
    }
}
