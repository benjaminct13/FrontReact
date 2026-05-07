package com.frontreact.service;

import com.frontreact.domain.ActuatorCatalog;
import com.frontreact.domain.repository.ActuatorCatalogRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Component
public class ActuatorCatalogBootstrapService {

    private static final Map<String, SeedActuator> CANONICAL_ACTUATORS = Map.of(
        "ACT-0001", new SeedActuator("VENTILADOR", "Ventilador", "estado"),
        "ACT-0002", new SeedActuator("RIEGO", "Riego", "estado"),
        "ACT-0003", new SeedActuator("LUZ", "Luz", "estado"),
        "ACT-0004", new SeedActuator("EXTRACTORES_AIRE", "Extractores de Aire", "estado"),
        "ACT-0005", new SeedActuator("MALLA", "Malla", "estado")
    );

    private final ActuatorCatalogRepository repository;

    public ActuatorCatalogBootstrapService(ActuatorCatalogRepository repository) {
        this.repository = repository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void repairCanonicalCatalog() {
        for (Map.Entry<String, SeedActuator> entry : CANONICAL_ACTUATORS.entrySet()) {
            String id = entry.getKey();
            SeedActuator seed = entry.getValue();

            if (repository.existsById(id)) {
                continue;
            }

            ActuatorCatalog actuator = new ActuatorCatalog();
            actuator.setId(id);
            actuator.setCode(seed.code());
            actuator.setName(seed.name());
            actuator.setUnit(seed.unit());
            repository.save(actuator);
        }
    }

    private record SeedActuator(String code, String name, String unit) {
    }
}
