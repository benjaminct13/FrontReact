package com.frontreact.domain.repository;

import com.frontreact.domain.entity.Greenhouse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface GreenhouseRepository extends JpaRepository<Greenhouse, String> {

    List<Greenhouse> findByUserId(String userId);

    List<Greenhouse> findByUserId(String userId, Pageable pageable);

    long countByUserId(String userId);

    boolean existsByUserIdAndNameNormalized(String userId, String nameNormalized);

    boolean existsByUserIdAndNameNormalizedAndIdNot(String userId, String nameNormalized, String id);
}
