package com.frontreact.service;

import com.frontreact.domain.SimulationSession;
import com.frontreact.domain.repository.SimulationSessionRepository;
import com.frontreact.exception.NotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(readOnly = true)
public class SessionValidator {

    private final AuthenticatedUserResolver userResolver;
    private final SimulationSessionRepository sessionRepository;

    public SessionValidator(AuthenticatedUserResolver userResolver, SimulationSessionRepository sessionRepository) {
        this.userResolver = userResolver;
        this.sessionRepository = sessionRepository;
    }

    public SimulationSession requireSession(String sessionId) {
        String userId = userResolver.requireUserId();
        return sessionRepository.findByIdAndUserId(sessionId, userId)
            .orElseThrow(() -> new NotFoundException("Simulation session not found"));
    }
}
