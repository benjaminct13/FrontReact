package com.frontreact.api.controller;

import com.frontreact.api.request.CreateGreenhouseRequest;
import com.frontreact.api.response.GreenhouseResponse;
import com.frontreact.api.request.UpdateGreenhouseRequest;
import com.frontreact.service.GreenhouseService;
import com.frontreact.service.GreenhouseService.GreenhousePageResult;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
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
@RequestMapping("/api/greenhouses")
public class GreenhouseController {

    private final GreenhouseService greenhouseService;

    public GreenhouseController(GreenhouseService greenhouseService) {
        this.greenhouseService = greenhouseService;
    }

    @GetMapping
    public ResponseEntity<List<GreenhouseResponse>> list(
        @RequestParam(required = false) String userId,
        @RequestParam(required = false) Integer page,
        @RequestParam(required = false) Integer size
    ) {
        GreenhousePageResult result = greenhouseService.findAllPage(userId, page, size);

        HttpHeaders headers = new HttpHeaders();
        headers.add("X-Total-Count", String.valueOf(result.total()));

        return ResponseEntity.ok().headers(headers).body(result.items());
    }

    @GetMapping("/{id}")
    public GreenhouseResponse getById(@PathVariable String id) {
        return greenhouseService.findById(id);
    }

    @PostMapping
    public ResponseEntity<GreenhouseResponse> create(@Valid @RequestBody CreateGreenhouseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(greenhouseService.create(request));
    }

    @PutMapping("/{id}")
    public GreenhouseResponse update(@PathVariable String id, @Valid @RequestBody UpdateGreenhouseRequest request) {
        return greenhouseService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        greenhouseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
