package com.frontreact.domain.repository;

import com.frontreact.domain.entity.Crop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface CropRepository extends JpaRepository<Crop, String> {

    List<Crop> findByUserId(String userId);

    boolean existsByUserIdAndNameNormalized(String userId, String nameNormalized);

    boolean existsByUserIdAndNameNormalizedAndIdNot(String userId, String nameNormalized, String id);
}
