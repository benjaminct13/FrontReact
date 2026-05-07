package com.frontreact.validation;

import org.springframework.stereotype.Component;

@Component
public class SensorUnitValidator {

    public String validateAndNormalize(String unit) {
        if (unit == null || unit.trim().isEmpty()) {
            throw new IllegalArgumentException("unidad: La unidad es obligatoria");
        }
        return unit.trim();
    }
}
