package com.frontreact.domain.repository;

import com.frontreact.domain.ActuatorState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ActuatorStateRepository extends JpaRepository<ActuatorState, String> {
    List<ActuatorState> findBySessionIdOrderByActuatorKey(String sessionId);
    Optional<ActuatorState> findBySessionIdAndActuatorKey(String sessionId, String actuatorKey);
    long countBySessionIdAndIsActiveTrue(String sessionId);
}
