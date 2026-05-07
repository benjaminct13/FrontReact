package com.frontreact.service;

import com.frontreact.exception.ConflictException;
import com.frontreact.dto.UpdateSensorUnitRequest;
import com.frontreact.domain.SensorCatalog;
import org.springframework.stereotype.Component;

@Component
public class SensorCatalogConcurrencyValidator {

    public void validate(SensorCatalog current, UpdateSensorUnitRequest request) {
        if (request.expectedVersion() == null && request.expectedUpdatedAt() == null) {
            throw new IllegalArgumentException("Debe enviarse expectedVersion o expectedUpdatedAt");
        }

        if (request.expectedVersion() != null && !request.expectedVersion().equals(current.getVersion())) {
            throw new ConflictException("Conflicto de concurrencia: version desactualizada");
        }

        if (request.expectedUpdatedAt() != null && !request.expectedUpdatedAt().equals(current.getUpdatedAt())) {
            throw new ConflictException("Conflicto de concurrencia: fecha de actualizacion desactualizada");
        }
    }
}
