package com.frontreact.domain.repository;

import com.frontreact.domain.SimulationSession;
import com.frontreact.domain.SimulationSessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SimulationSessionRepository extends JpaRepository<SimulationSession, String> {
    Optional<SimulationSession> findByIdAndUserId(String id, String userId);
    Optional<SimulationSession> findByUserIdAndGreenhouseIdAndStatus(String userId, String greenhouseId, SimulationSessionStatus status);
}
