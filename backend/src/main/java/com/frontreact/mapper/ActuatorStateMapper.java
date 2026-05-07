package com.frontreact.mapper;

import com.frontreact.domain.ActuatorState;
import com.frontreact.dto.ActuatorStateResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ActuatorStateMapper {
    @Mapping(source = "active", target = "isActive")
    ActuatorStateResponse toResponse(ActuatorState s);
}
