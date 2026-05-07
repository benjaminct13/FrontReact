package com.frontreact.domain.repository;

import com.frontreact.domain.ActuatorCatalog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ActuatorCatalogRepository extends JpaRepository<ActuatorCatalog, String> {

    List<ActuatorCatalog> findAllByOrderByCodeAsc();

    Optional<ActuatorCatalog> findByCode(String code);
}
