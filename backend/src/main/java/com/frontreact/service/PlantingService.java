package com.frontreact.service;

import com.frontreact.exception.ConflictException;
import com.frontreact.exception.NotFoundException;
import com.frontreact.domain.entity.Crop;
import com.frontreact.domain.repository.CropRepository;
import com.frontreact.domain.entity.Greenhouse;
import com.frontreact.domain.repository.GreenhouseRepository;
import com.frontreact.api.mapper.PlantingMapper;
import com.frontreact.api.request.PlantingRequest;
import com.frontreact.api.response.PlantingResponse;
import com.frontreact.domain.entity.Planting;
import com.frontreact.domain.repository.PlantingRepository;
import com.frontreact.domain.enums.PlantingStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class PlantingService {

    private final PlantingRepository plantingRepository;
    private final GreenhouseRepository greenhouseRepository;
    private final CropRepository cropRepository;
    private final PlantingMapper plantingMapper;
    private final IdProvider idProvider;
    private final DomainValidator domainValidator;

    public PlantingService(
        PlantingRepository plantingRepository,
        GreenhouseRepository greenhouseRepository,
        CropRepository cropRepository,
        PlantingMapper plantingMapper,
        IdProvider idProvider,
        DomainValidator domainValidator
    ) {
        this.plantingRepository = plantingRepository;
        this.greenhouseRepository = greenhouseRepository;
        this.cropRepository = cropRepository;
        this.plantingMapper = plantingMapper;
        this.idProvider = idProvider;
        this.domainValidator = domainValidator;
    }

    @Transactional(readOnly = true)
    public List<PlantingResponse> findAll(String userId, String statusFilter) {
        if (userId == null) {
            throw new IllegalArgumentException("userId es obligatorio");
        }

        List<Planting> items;
        String normalized = statusFilter == null ? "ACTIVE" : statusFilter.trim().toUpperCase(Locale.ROOT);
        if (normalized.isBlank() || "ACTIVE".equals(normalized)) {
            items = plantingRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, PlantingStatus.ACTIVE);
        } else if ("INACTIVE".equals(normalized)) {
            items = plantingRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, PlantingStatus.INACTIVE);
        } else if ("ALL".equals(normalized)) {
            items = plantingRepository.findByUserIdOrderByCreatedAtDesc(userId);
        } else {
            throw new IllegalArgumentException("status debe ser ACTIVE, INACTIVE o ALL");
        }

        Map<String, Greenhouse> greenhouseById = greenhouseRepository.findByUserId(userId)
            .stream()
            .collect(Collectors.toMap(Greenhouse::getId, Function.identity()));
        Map<String, Crop> cropById = cropRepository.findByUserId(userId)
            .stream()
            .collect(Collectors.toMap(Crop::getId, Function.identity()));

        return items.stream()
            .map(planting -> toResponse(planting, greenhouseById, cropById))
            .toList();
    }

    public PlantingResponse create(PlantingRequest request) {
        domainValidator.requireUserExists(request.userId());
        Greenhouse greenhouse = domainValidator.requireGreenhouseOwned(request.greenhouseId(), request.userId());
        Crop crop = domainValidator.requireCropOwned(request.cropId(), request.userId());
        validateDates(request);

        if (request.status() == PlantingStatus.ACTIVE && plantingRepository.existsByUserIdAndGreenhouseIdAndCropIdAndStatus(
            request.userId(),
            request.greenhouseId(),
            request.cropId(),
            PlantingStatus.ACTIVE
        )) {
            throw new ConflictException("Ya existe una plantacion activa para este invernadero y cultivo");
        }

        Planting planting = new Planting();
        long seq = idProvider.nextSequence(IdConstants.SEQ_PLANTING);
        planting.setId(IdConstants.format(IdConstants.PREF_PLA, seq));
        planting.setUserId(request.userId());
        planting.setGreenhouseId(request.greenhouseId());
        planting.setCropId(request.cropId());
        planting.setPlantedAt(request.plantedAt());
        planting.setFinishedAt(request.finishedAt());
        planting.setStatus(request.status());

        Planting saved = plantingRepository.save(planting);
        return plantingMapper.toResponse(saved, greenhouse.getName(), crop.getName());
    }

    public PlantingResponse update(String id, PlantingRequest request) {
        Planting planting = plantingRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Plantacion not found"));

        domainValidator.requireUserExists(request.userId());
        Greenhouse greenhouse = domainValidator.requireGreenhouseOwned(request.greenhouseId(), request.userId());
        Crop crop = domainValidator.requireCropOwned(request.cropId(), request.userId());
        validateDates(request);

        if (request.status() == PlantingStatus.ACTIVE && plantingRepository.existsByUserIdAndGreenhouseIdAndCropIdAndStatusAndIdNot(
            request.userId(),
            request.greenhouseId(),
            request.cropId(),
            PlantingStatus.ACTIVE,
            id
        )) {
            throw new ConflictException("Ya existe una plantacion activa para este invernadero y cultivo");
        }

        planting.setUserId(request.userId());
        planting.setGreenhouseId(request.greenhouseId());
        planting.setCropId(request.cropId());
        planting.setPlantedAt(request.plantedAt());
        planting.setFinishedAt(request.finishedAt());
        planting.setStatus(request.status());

        Planting saved = plantingRepository.save(planting);
        return plantingMapper.toResponse(saved, greenhouse.getName(), crop.getName());
    }

    public PlantingResponse deleteSoft(String id) {
        Planting planting = plantingRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Plantacion not found"));

        planting.setStatus(PlantingStatus.INACTIVE);
        if (planting.getFinishedAt() == null) {
            planting.setFinishedAt(LocalDateTime.now());
        }

        Planting saved = plantingRepository.save(planting);
        Greenhouse greenhouse = greenhouseRepository.findById(saved.getGreenhouseId())
            .orElseThrow(() -> new NotFoundException("Greenhouse not found"));
        Crop crop = cropRepository.findById(saved.getCropId())
            .orElseThrow(() -> new NotFoundException("Crop not found"));

        return plantingMapper.toResponse(saved, greenhouse.getName(), crop.getName());
    }

    private PlantingResponse toResponse(Planting planting, Map<String, Greenhouse> greenhouseById, Map<String, Crop> cropById) {
        Greenhouse greenhouse = greenhouseById.get(planting.getGreenhouseId());
        Crop crop = cropById.get(planting.getCropId());
        return plantingMapper.toResponse(
            planting,
            greenhouse == null ? "Invernadero" : greenhouse.getName(),
            crop == null ? "Cultivo" : crop.getName()
        );
    }

    

    private void validateDates(PlantingRequest request) {
        if (request.finishedAt() != null && request.finishedAt().isBefore(request.plantedAt())) {
            throw new IllegalArgumentException("fechaFinalizado debe ser mayor o igual a fechaPlantado");
        }

        if (request.status() == PlantingStatus.INACTIVE && request.finishedAt() == null) {
            throw new IllegalArgumentException("fechaFinalizado es obligatoria cuando estado es INACTIVE");
        }
    }
}
