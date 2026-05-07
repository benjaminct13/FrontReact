package com.frontreact.service;

import com.frontreact.dto.ActuatorStateResponse;
 
import com.frontreact.domain.repository.ActuatorStateRepository;
 
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ActuatorStateService {

    private final SessionValidator sessionValidator;
    private final ActuatorStateRepository actuatorStateRepository;
    private final GenericStateHandler genericStateHandler;
    private final com.frontreact.mapper.ActuatorStateMapper actuatorStateMapper;

    public ActuatorStateService(
        SessionValidator sessionValidator,
        ActuatorStateRepository actuatorStateRepository,
        GenericStateHandler genericStateHandler,
        com.frontreact.mapper.ActuatorStateMapper actuatorStateMapper
    ) {
        this.sessionValidator = sessionValidator;
        this.actuatorStateRepository = actuatorStateRepository;
        this.genericStateHandler = genericStateHandler;
        this.actuatorStateMapper = actuatorStateMapper;
    }

    @Transactional(readOnly = true)
    public List<ActuatorStateResponse> listStates(String sessionId) {
        return genericStateHandler.listStates(
            sessionId,
            sessionValidator,
            actuatorStateRepository::findBySessionIdOrderByActuatorKey,
            actuatorStateMapper::toResponse
        );
    }

    public ActuatorStateResponse toggleState(String sessionId, String actuatorKey, boolean isActive) {
        GenericStateHandler.ToggleSpec<com.frontreact.domain.ActuatorState, ActuatorStateResponse> spec =
            new GenericStateHandler.ToggleSpec<com.frontreact.domain.ActuatorState, ActuatorStateResponse>(
                actuatorStateRepository::findBySessionIdAndActuatorKey,
                com.frontreact.domain.ActuatorState::setActive,
                actuatorStateRepository::save,
                actuatorStateMapper::toResponse,
                "Actuator not found in session"
            );

        return genericStateHandler.toggleState(sessionId, sessionValidator, spec, actuatorKey, isActive);
    }

    

    
}
