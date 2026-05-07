package com.frontreact.domain.repository;

import com.frontreact.domain.entity.GreenhouseActuator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GreenhouseActuatorRepository extends JpaRepository<GreenhouseActuator, String> {

    List<GreenhouseActuator> findByGreenhouseId(String greenhouseId);

    List<GreenhouseActuator> findByGreenhouseIdIn(List<String> greenhouseIds);

    void deleteByGreenhouseId(String greenhouseId);
}
