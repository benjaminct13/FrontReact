package com.frontreact.service;

import com.frontreact.exception.NotFoundException;
import com.frontreact.dto.SensorCatalogResponse;
import com.frontreact.dto.UpdateSensorUnitRequest;
import com.frontreact.domain.SensorCatalog;
import com.frontreact.domain.repository.SensorCatalogRepository;
import com.frontreact.validation.SensorUnitValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;



@Service
@Transactional
public class SensorCatalogCommandService {

    private final SensorCatalogRepository repository;
    private final SensorUnitValidator unitValidator;
    private final SensorCatalogConcurrencyValidator concurrencyValidator;

    public SensorCatalogCommandService(
        SensorCatalogRepository repository,
        SensorUnitValidator unitValidator,
        SensorCatalogConcurrencyValidator concurrencyValidator
    ) {
        this.repository = repository;
        this.unitValidator = unitValidator;
        this.concurrencyValidator = concurrencyValidator;
    }

    public SensorCatalogResponse updateUnit(String id, UpdateSensorUnitRequest request) {
        SensorCatalog current = repository.findById(id)
            .orElseThrow(() -> new NotFoundException("Sensor no encontrado"));

        concurrencyValidator.validate(current, request);
        current.setUnit(unitValidator.validateAndNormalize(request.unidad()));

        repository.saveAndFlush(current);

        SensorCatalog saved = repository.findById(id)
            .orElseThrow(() -> new NotFoundException("Sensor no encontrado"));
        return new SensorCatalogResponse(
            saved.getId(),
            saved.getCode(),
            saved.getName(),
            saved.getUnit(),
            saved.getVersion() == null ? 0L : saved.getVersion(),
            saved.getCreatedAt(),
            saved.getUpdatedAt()
        );
    }
}
