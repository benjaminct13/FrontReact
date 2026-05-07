package com.frontreact.domain.repository;

import com.frontreact.domain.SensorCatalog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface SensorCatalogRepository extends JpaRepository<SensorCatalog, String> {

    List<SensorCatalog> findAllByOrderByCodeAsc();

    Optional<SensorCatalog> findByCode(String code);
}
