package com.frontreact.domain.repository;

import com.frontreact.domain.ClimateEventState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClimateEventStateRepository extends JpaRepository<ClimateEventState, String> {
    List<ClimateEventState> findBySessionIdOrderByEventKey(String sessionId);
    Optional<ClimateEventState> findBySessionIdAndEventKey(String sessionId, String eventKey);
    long countBySessionIdAndIsActiveTrue(String sessionId);
}
