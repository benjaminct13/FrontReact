package com.frontreact.api.mapper;

import com.frontreact.api.response.PlantingResponse;
import com.frontreact.domain.entity.Planting;
import org.springframework.stereotype.Component;

@Component
public class PlantingMapper {

    public PlantingResponse toResponse(Planting planting, String greenhouseName, String cropName) {
        return new PlantingResponse(
            planting.getId(),
            planting.getUserId(),
            planting.getGreenhouseId(),
            greenhouseName,
            planting.getCropId(),
            cropName,
            planting.getPlantedAt(),
            planting.getFinishedAt(),
            planting.getStatus(),
            planting.getCreatedAt(),
            planting.getUpdatedAt()
        );
    }
}
