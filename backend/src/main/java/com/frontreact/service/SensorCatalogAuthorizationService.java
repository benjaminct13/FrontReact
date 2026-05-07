package com.frontreact.service;

import com.frontreact.exception.ForbiddenException;
import org.springframework.stereotype.Component;

@Component
public class SensorCatalogAuthorizationService {

    public void ensureAdminRole(String roleHeader) {
        String role = roleHeader == null ? "" : roleHeader.trim();
        if (!"ADMIN".equalsIgnoreCase(role) && !"ROLE_ADMIN".equalsIgnoreCase(role)) {
            throw new ForbiddenException("Permisos insuficientes para actualizar unidad de sensor");
        }
    }
}
