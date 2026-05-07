package com.frontreact.service;

import com.frontreact.dto.SensorCatalogResponse;
import com.frontreact.domain.SensorCatalog;
import com.frontreact.domain.repository.SensorCatalogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SensorCatalogQueryService {

    private final SensorCatalogRepository repository;

    public SensorCatalogQueryService(SensorCatalogRepository repository) {
        this.repository = repository;
    }

    public List<SensorCatalogResponse> findAll() {
        return repository.findAllByOrderByCodeAsc().stream().map(this::toResponse).toList();
    }

    private SensorCatalogResponse toResponse(SensorCatalog sensor) {
        return new SensorCatalogResponse(
            sensor.getId(),
            sensor.getCode(),
            sensor.getName(),
            sensor.getUnit(),
            sensor.getVersion() == null ? 0L : sensor.getVersion(),
            sensor.getCreatedAt(),
            sensor.getUpdatedAt()
        );
    }
}
