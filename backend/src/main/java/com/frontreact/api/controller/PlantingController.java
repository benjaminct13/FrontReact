package com.frontreact.api.controller;

import com.frontreact.api.request.PlantingRequest;
import com.frontreact.api.response.PlantingResponse;
import com.frontreact.service.PlantingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/api/plantings")
public class PlantingController {

    private final PlantingService plantingService;

    public PlantingController(PlantingService plantingService) {
        this.plantingService = plantingService;
    }

    @GetMapping
    public List<PlantingResponse> list(
        @RequestParam String userId,
        @RequestParam(defaultValue = "ACTIVE") String status
    ) {
        return plantingService.findAll(userId, status);
    }

    @PostMapping
    public ResponseEntity<PlantingResponse> create(@Valid @RequestBody PlantingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(plantingService.create(request));
    }

    @PutMapping("/{id}")
    public PlantingResponse update(@PathVariable String id, @Valid @RequestBody PlantingRequest request) {
        return plantingService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public PlantingResponse delete(@PathVariable String id) {
        return plantingService.deleteSoft(id);
    }
}
