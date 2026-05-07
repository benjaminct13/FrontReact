package com.frontreact.domain.repository;

import com.frontreact.domain.entity.Planting;
import com.frontreact.domain.enums.PlantingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface PlantingRepository extends JpaRepository<Planting, String> {

    List<Planting> findByUserIdOrderByCreatedAtDesc(String userId);

    List<Planting> findByUserIdAndStatusOrderByCreatedAtDesc(String userId, PlantingStatus status);

    boolean existsByUserIdAndGreenhouseIdAndCropIdAndStatus(
        String userId,
        String greenhouseId,
        String cropId,
        PlantingStatus status
    );

    boolean existsByUserIdAndGreenhouseIdAndCropIdAndStatusAndIdNot(
        String userId,
        String greenhouseId,
        String cropId,
        PlantingStatus status,
        String id
    );

    boolean existsByUserIdAndCropIdAndStatus(
        String userId,
        String cropId,
        PlantingStatus status
    );

    List<Planting> findByUserIdAndCropIdAndStatus(String userId, String cropId, PlantingStatus status);
}
