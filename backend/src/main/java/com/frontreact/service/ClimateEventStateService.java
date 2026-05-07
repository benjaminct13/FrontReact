package com.frontreact.service;

import com.frontreact.dto.ClimateEventStateResponse;
import com.frontreact.domain.ClimateEventState;
import com.frontreact.domain.repository.ClimateEventStateRepository;
 
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClimateEventStateService {

    private final SessionValidator sessionValidator;
    private final ClimateEventStateRepository climateEventStateRepository;
    private final GenericStateHandler genericStateHandler;
    private final com.frontreact.mapper.ClimateEventStateMapper climateEventStateMapper;

    public ClimateEventStateService(
        SessionValidator sessionValidator,
        ClimateEventStateRepository climateEventStateRepository,
        GenericStateHandler genericStateHandler,
        com.frontreact.mapper.ClimateEventStateMapper climateEventStateMapper
    ) {
        this.sessionValidator = sessionValidator;
        this.climateEventStateRepository = climateEventStateRepository;
        this.genericStateHandler = genericStateHandler;
        this.climateEventStateMapper = climateEventStateMapper;
    }

    @Transactional(readOnly = true)
    public List<ClimateEventStateResponse> listStates(String sessionId) {
        return genericStateHandler.listStates(
            sessionId,
            sessionValidator,
            climateEventStateRepository::findBySessionIdOrderByEventKey,
            climateEventStateMapper::toResponse
        );
    }

    public ClimateEventStateResponse toggleState(String sessionId, String eventKey, boolean isActive) {
        GenericStateHandler.ToggleSpec<ClimateEventState, ClimateEventStateResponse> spec =
            new GenericStateHandler.ToggleSpec<ClimateEventState, ClimateEventStateResponse>(
                climateEventStateRepository::findBySessionIdAndEventKey,
                ClimateEventState::setActive,
                climateEventStateRepository::save,
                climateEventStateMapper::toResponse,
                "Climate event not found in session"
            );

        return genericStateHandler.toggleState(sessionId, sessionValidator, spec, eventKey, isActive);
    }

    

    
}
