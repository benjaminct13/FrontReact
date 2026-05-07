package com.frontreact.domain.repository;

import com.frontreact.domain.entity.GreenhouseSensor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GreenhouseSensorRepository extends JpaRepository<GreenhouseSensor, String> {

    List<GreenhouseSensor> findByGreenhouseId(String greenhouseId);

    List<GreenhouseSensor> findByGreenhouseIdIn(List<String> greenhouseIds);

    void deleteByGreenhouseId(String greenhouseId);
}
