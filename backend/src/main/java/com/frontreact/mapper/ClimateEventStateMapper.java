package com.frontreact.mapper;

import com.frontreact.domain.ClimateEventState;
import com.frontreact.dto.ClimateEventStateResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ClimateEventStateMapper {
    @Mapping(source = "active", target = "isActive")
    ClimateEventStateResponse toResponse(ClimateEventState s);
}
