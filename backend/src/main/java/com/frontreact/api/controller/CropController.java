package com.frontreact.api.controller;

import com.frontreact.api.request.CreateCropRequest;
import com.frontreact.api.response.CropResponse;
import com.frontreact.api.request.UpdateCropRequest;
import com.frontreact.service.CropService;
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
@RequestMapping("/api/crops")
public class CropController {

    private final CropService cropService;

    public CropController(CropService cropService) {
        this.cropService = cropService;
    }

    @GetMapping
    public List<CropResponse> list(@RequestParam(required = false) String userId) {
        return cropService.findAll(userId);
    }

    @GetMapping("/{id}")
    public CropResponse getById(@PathVariable String id) {
        return cropService.findById(id);
    }

    @PostMapping
    public ResponseEntity<CropResponse> create(@Valid @RequestBody CreateCropRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cropService.create(request));
    }

    @PutMapping("/{id}")
    public CropResponse update(@PathVariable String id, @Valid @RequestBody UpdateCropRequest request) {
        return cropService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        cropService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
