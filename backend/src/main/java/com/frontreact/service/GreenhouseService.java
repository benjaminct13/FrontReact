package com.frontreact.service;

import com.frontreact.exception.ConflictException;
import com.frontreact.exception.NotFoundException;
import com.frontreact.api.request.CreateGreenhouseRequest;
import com.frontreact.api.response.GreenhouseResponse;
import com.frontreact.api.request.UpdateGreenhouseRequest;
import com.frontreact.domain.entity.Greenhouse;
import com.frontreact.domain.entity.GreenhouseActuator;
import com.frontreact.domain.entity.GreenhouseSensor;
import com.frontreact.domain.repository.GreenhouseRepository;
import com.frontreact.domain.repository.GreenhouseActuatorRepository;
import com.frontreact.domain.repository.GreenhouseSensorRepository;

import com.frontreact.domain.ActuatorCatalog;
import com.frontreact.domain.repository.ActuatorCatalogRepository;
import com.frontreact.domain.SensorCatalog;
import com.frontreact.domain.repository.SensorCatalogRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


@Service
@Transactional
public class GreenhouseService {

    private final GreenhouseRepository greenhouseRepository;
    private final DomainValidator domainValidator;
    private final IdProvider idProvider;
    private final GreenhouseSensorRepository greenhouseSensorRepository;
    private final GreenhouseActuatorRepository greenhouseActuatorRepository;
    private final SensorCatalogRepository sensorCatalogRepository;
    private final ActuatorCatalogRepository actuatorCatalogRepository;

    public GreenhouseService(
        GreenhouseRepository greenhouseRepository,
        IdProvider idProvider,
        GreenhouseSensorRepository greenhouseSensorRepository,
        GreenhouseActuatorRepository greenhouseActuatorRepository,
        SensorCatalogRepository sensorCatalogRepository,
        ActuatorCatalogRepository actuatorCatalogRepository,
        DomainValidator domainValidator
    ) {
        this.greenhouseRepository = greenhouseRepository;
        this.idProvider = idProvider;
        this.greenhouseSensorRepository = greenhouseSensorRepository;
        this.greenhouseActuatorRepository = greenhouseActuatorRepository;
        this.sensorCatalogRepository = sensorCatalogRepository;
        this.actuatorCatalogRepository = actuatorCatalogRepository;
        this.domainValidator = domainValidator;
    }

    @Transactional(readOnly = true)
    public List<GreenhouseResponse> findAll(String userId) {
        return loadPageData(userId, null, null).items();
    }

    @Transactional(readOnly = true)
    public GreenhousePageResult findAllPage(String userId, Integer page, Integer size) {
        return loadPageData(userId, page, size);
    }

    private GreenhousePageResult loadPageData(String userId, Integer page, Integer size) {
        boolean usePagination = page != null && size != null && page >= 0 && size > 0;

        List<Greenhouse> items;
        if (userId == null) {
            items = usePagination
                ? greenhouseRepository.findAll(PageRequest.of(page, size)).getContent()
                : greenhouseRepository.findAll();
        } else {
            items = usePagination
                ? greenhouseRepository.findByUserId(userId, PageRequest.of(page, size))
                : greenhouseRepository.findByUserId(userId);
        }

        long total = userId == null
            ? greenhouseRepository.count()
            : greenhouseRepository.countByUserId(userId);

        if (items.isEmpty()) {
            return new GreenhousePageResult(List.of(), total);
        }

        List<String> greenhouseIds = items.stream().map(Greenhouse::getId).toList();
        Map<String, List<GreenhouseSensor>> assignmentsByGreenhouse = new HashMap<>();
        for (GreenhouseSensor assignment : greenhouseSensorRepository.findByGreenhouseIdIn(greenhouseIds)) {
            assignmentsByGreenhouse
                .computeIfAbsent(assignment.getGreenhouseId(), key -> new ArrayList<>())
                .add(assignment);
        }

        Map<String, List<GreenhouseActuator>> actuatorAssignmentsByGreenhouse = new HashMap<>();
        for (GreenhouseActuator assignment : greenhouseActuatorRepository.findByGreenhouseIdIn(greenhouseIds)) {
            actuatorAssignmentsByGreenhouse
                .computeIfAbsent(assignment.getGreenhouseId(), key -> new ArrayList<>())
                .add(assignment);
        }

        Map<String, String> sensorNameById = sensorCatalogRepository.findAll().stream()
            .collect(java.util.stream.Collectors.toMap(SensorCatalog::getId, SensorCatalog::getName));

        Map<String, String> actuatorNameById = actuatorCatalogRepository.findAll().stream()
            .collect(java.util.stream.Collectors.toMap(ActuatorCatalog::getId, ActuatorCatalog::getName));

        List<GreenhouseResponse> mapped = items.stream()
            .map(greenhouse -> toResponse(
                greenhouse,
                assignmentsByGreenhouse.getOrDefault(greenhouse.getId(), List.of()),
                actuatorAssignmentsByGreenhouse.getOrDefault(greenhouse.getId(), List.of()),
                sensorNameById,
                actuatorNameById
            ))
            .toList();

        return new GreenhousePageResult(mapped, total);
    }

    @Transactional(readOnly = true)
    public GreenhouseResponse findById(String id) {
        Greenhouse greenhouse = greenhouseRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Greenhouse not found"));

        List<GreenhouseSensor> assignments = greenhouseSensorRepository.findByGreenhouseId(id);
        List<GreenhouseActuator> actuatorAssignments = greenhouseActuatorRepository.findByGreenhouseId(id);
        Map<String, String> sensorNameById = sensorCatalogRepository.findAll().stream()
            .collect(java.util.stream.Collectors.toMap(SensorCatalog::getId, SensorCatalog::getName));
        Map<String, String> actuatorNameById = actuatorCatalogRepository.findAll().stream()
            .collect(java.util.stream.Collectors.toMap(ActuatorCatalog::getId, ActuatorCatalog::getName));
        return toResponse(greenhouse, assignments, actuatorAssignments, sensorNameById, actuatorNameById);
    }

    public GreenhouseResponse create(CreateGreenhouseRequest request) {
        domainValidator.requireUserExists(request.userId());

        String normalizedName = normalize(request.name());
        if (greenhouseRepository.existsByUserIdAndNameNormalized(request.userId(), normalizedName)) {
            throw new ConflictException("Greenhouse name already exists for this user");
        }

        Greenhouse greenhouse = new Greenhouse();
        long seq = idProvider.nextSequence(IdConstants.SEQ_GREENHOUSE);
        greenhouse.setId(IdConstants.format(IdConstants.PREF_INV, seq));
        greenhouse.setUserId(request.userId());
        greenhouse.setName(request.name().trim());
        greenhouse.setNameNormalized(normalizedName);
        greenhouse.setLocation(cleanNullable(request.location()));
        greenhouse.setStatus(request.status());

        Greenhouse saved = greenhouseRepository.save(greenhouse);
        List<GreenhouseSensor> assignments = saveSensorAssignments(saved.getId(), request.sensorIds());
        List<GreenhouseActuator> actuatorAssignments = saveActuatorAssignments(saved.getId(), request.actuatorIds());
        Map<String, String> sensorNameById = sensorCatalogRepository.findAll().stream()
            .collect(java.util.stream.Collectors.toMap(SensorCatalog::getId, SensorCatalog::getName));
        Map<String, String> actuatorNameById = actuatorCatalogRepository.findAll().stream()
            .collect(java.util.stream.Collectors.toMap(ActuatorCatalog::getId, ActuatorCatalog::getName));
        return toResponse(saved, assignments, actuatorAssignments, sensorNameById, actuatorNameById);
    }

    public GreenhouseResponse update(String id, UpdateGreenhouseRequest request) {
        Greenhouse greenhouse = greenhouseRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Greenhouse not found"));

        domainValidator.requireUserExists(request.userId());

        String normalizedName = normalize(request.name());
        if (greenhouseRepository.existsByUserIdAndNameNormalizedAndIdNot(request.userId(), normalizedName, id)) {
            throw new ConflictException("Greenhouse name already exists for this user");
        }

        greenhouse.setUserId(request.userId());
        greenhouse.setName(request.name().trim());
        greenhouse.setNameNormalized(normalizedName);
        greenhouse.setLocation(cleanNullable(request.location()));
        greenhouse.setStatus(request.status());

        Greenhouse saved = greenhouseRepository.save(greenhouse);

        List<GreenhouseSensor> assignments;
        if (request.sensorIds() != null) {
            assignments = saveSensorAssignments(saved.getId(), request.sensorIds());
        } else {
            assignments = greenhouseSensorRepository.findByGreenhouseId(saved.getId());
        }

        List<GreenhouseActuator> actuatorAssignments;
        if (request.actuatorIds() != null) {
            actuatorAssignments = saveActuatorAssignments(saved.getId(), request.actuatorIds());
        } else {
            actuatorAssignments = greenhouseActuatorRepository.findByGreenhouseId(saved.getId());
        }

        Map<String, String> sensorNameById = sensorCatalogRepository.findAll().stream()
            .collect(java.util.stream.Collectors.toMap(SensorCatalog::getId, SensorCatalog::getName));
        Map<String, String> actuatorNameById = actuatorCatalogRepository.findAll().stream()
            .collect(java.util.stream.Collectors.toMap(ActuatorCatalog::getId, ActuatorCatalog::getName));
        return toResponse(saved, assignments, actuatorAssignments, sensorNameById, actuatorNameById);
    }

    public void delete(String id) {
        if (!greenhouseRepository.existsById(id)) {
            throw new NotFoundException("Greenhouse not found");
        }
        greenhouseRepository.deleteById(id);
    }

    

    private String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private String cleanNullable(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private List<GreenhouseSensor> saveSensorAssignments(String greenhouseId, List<String> sensorIds) {
        if (sensorIds == null || sensorIds.isEmpty()) {
            throw new IllegalArgumentException("Selecciona al menos un sensor para el invernadero");
        }

        for (String sensorId : sensorIds) {
            if (!sensorCatalogRepository.existsById(sensorId)) {
                throw new NotFoundException("Sensor no encontrado: " + sensorId);
            }
        }

        greenhouseSensorRepository.deleteByGreenhouseId(greenhouseId);

        List<String> existingIds = greenhouseSensorRepository.findAll().stream().map(GreenhouseSensor::getId).toList();
        List<GreenhouseSensor> created = new ArrayList<>();
        for (String sensorId : sensorIds.stream().distinct().toList()) {
            GreenhouseSensor assignment = new GreenhouseSensor();
            long sseq = idProvider.nextSequence(IdConstants.SEQ_GREENHOUSE_SENSOR);
            assignment.setId(IdConstants.format(IdConstants.PREF_INS, sseq));
            assignment.setGreenhouseId(greenhouseId);
            assignment.setSensorId(sensorId);
            assignment.setOperationalStatus("OPERATIVE");
            created.add(assignment);
        }

        return greenhouseSensorRepository.saveAll(created);
    }

    private List<GreenhouseActuator> saveActuatorAssignments(String greenhouseId, List<String> actuatorIds) {
        if (actuatorIds == null || actuatorIds.isEmpty()) {
            throw new IllegalArgumentException("Selecciona al menos un actuador para el invernadero");
        }

        for (String actuatorId : actuatorIds) {
            if (!actuatorCatalogRepository.existsById(actuatorId)) {
                throw new NotFoundException("Actuador no encontrado: " + actuatorId);
            }
        }

        greenhouseActuatorRepository.deleteByGreenhouseId(greenhouseId);

        List<String> existingIds = greenhouseActuatorRepository.findAll().stream().map(GreenhouseActuator::getId).toList();
        List<GreenhouseActuator> created = new ArrayList<>();
        for (String actuatorId : actuatorIds.stream().distinct().toList()) {
            GreenhouseActuator assignment = new GreenhouseActuator();
            long aseq = idProvider.nextSequence(IdConstants.SEQ_GREENHOUSE_ACTUATOR);
            assignment.setId(IdConstants.format(IdConstants.PREF_GAC, aseq));
            assignment.setGreenhouseId(greenhouseId);
            assignment.setActuatorId(actuatorId);
            assignment.setOperationalStatus("OPERATIVE");
            created.add(assignment);
        }

        return greenhouseActuatorRepository.saveAll(created);
    }

    private GreenhouseResponse toResponse(
        Greenhouse greenhouse,
        List<GreenhouseSensor> assignments,
        List<GreenhouseActuator> actuatorAssignments,
        Map<String, String> sensorNameById,
        Map<String, String> actuatorNameById
    ) {
        List<String> sensorIds = assignments.stream().map(GreenhouseSensor::getSensorId).toList();
        List<String> sensorNames = assignments.stream()
            .map(assignment -> sensorNameById.getOrDefault(assignment.getSensorId(), assignment.getSensorId()))
            .toList();

        List<String> actuatorIds = actuatorAssignments.stream().map(GreenhouseActuator::getActuatorId).toList();
        List<String> actuatorNames = actuatorAssignments.stream()
            .map(assignment -> actuatorNameById.getOrDefault(assignment.getActuatorId(), assignment.getActuatorId()))
            .toList();

        return new GreenhouseResponse(
            greenhouse.getId(),
            greenhouse.getUserId(),
            greenhouse.getName(),
            greenhouse.getLocation(),
            greenhouse.getStatus(),
            sensorIds,
            sensorNames,
            actuatorIds,
            actuatorNames,
            greenhouse.getCreatedAt(),
            greenhouse.getUpdatedAt()
        );
    }

    public record GreenhousePageResult(List<GreenhouseResponse> items, long total) {}
}
