package com.frontreact.service;

import com.frontreact.domain.SensorCatalog;
import com.frontreact.domain.repository.SensorCatalogRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;


@Component
public class SensorCatalogBootstrapService {

    private static final Map<String, SeedSensor> CANONICAL_SENSORS = Map.of(
        "SEN-0001", new SeedSensor("HUMEDAD", "Humedad", "%"),
        "SEN-0002", new SeedSensor("TEMPERATURA", "Temperatura", "°C"),
        "SEN-0003", new SeedSensor("LUZ", "Luz", "lux"),
        "SEN-0004", new SeedSensor("CO2", "CO2", "ppm")
    );

    private final SensorCatalogRepository repository;

    public SensorCatalogBootstrapService(SensorCatalogRepository repository) {
        this.repository = repository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void repairCanonicalCatalog() {
        for (Map.Entry<String, SeedSensor> entry : CANONICAL_SENSORS.entrySet()) {
            String id = entry.getKey();
            SeedSensor seed = entry.getValue();

            if (repository.existsById(id)) {
                continue;
            }

            SensorCatalog sensor = new SensorCatalog();
            sensor.setId(id);
            sensor.setCode(seed.code());
            sensor.setName(seed.name());
            sensor.setUnit(seed.unit());
            repository.save(sensor);
        }
    }

    private record SeedSensor(String code, String name, String unit) {
    }
}
