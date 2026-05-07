package com.frontreact.service;

import com.frontreact.exception.ForbiddenException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class AuthenticatedUserResolver {

    public String requireUserId() {
        HttpServletRequest request = currentRequest();
        String headerUserId = request.getHeader("X-User-Id");
        if (headerUserId != null && !headerUserId.isBlank()) {
            return headerUserId.trim();
        }

        String paramUserId = request.getParameter("userId");
        if (paramUserId != null && !paramUserId.isBlank()) {
            return paramUserId.trim();
        }

        throw new ForbiddenException("Missing authenticated user id");
    }

    private HttpServletRequest currentRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new ForbiddenException("Missing request context");
        }
        return attributes.getRequest();
    }
}
