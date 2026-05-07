package com.frontreact.api.controller;

import com.frontreact.exception.ConflictException;
import com.frontreact.dto.SensorCatalogResponse;
import com.frontreact.dto.UpdateSensorUnitRequest;
import com.frontreact.service.SensorCatalogAuthorizationService;
import com.frontreact.service.SensorCatalogCommandService;
import com.frontreact.service.SensorCatalogQueryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/sensors/catalog")
public class SensorCatalogController {

    private final SensorCatalogQueryService queryService;
    private final SensorCatalogCommandService commandService;
    private final SensorCatalogAuthorizationService authorizationService;

    public SensorCatalogController(
        SensorCatalogQueryService queryService,
        SensorCatalogCommandService commandService,
        SensorCatalogAuthorizationService authorizationService
    ) {
        this.queryService = queryService;
        this.commandService = commandService;
        this.authorizationService = authorizationService;
    }

    @GetMapping
    public List<SensorCatalogResponse> listCatalog() {
        return queryService.findAll();
    }

    @PutMapping("/{id}")
    public SensorCatalogResponse updateUnit(
        @PathVariable String id,
        @Valid @RequestBody UpdateSensorUnitRequest request,
        @RequestHeader(name = "X-User-Role", required = false) String role
    ) {
        authorizationService.ensureAdminRole(role);
        return commandService.updateUnit(id, request);
    }

    @PostMapping
    public Map<String, String> createBlocked() {
        throw new ConflictException("No se permite crear sensores en esta iteracion");
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteBlocked(@PathVariable String id) {
        throw new ConflictException("No se permite eliminar sensores en esta iteracion");
    }
}
