package com.restaurant.reservation_api.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

/**
 * Handler for unauthorized requests (403 Forbidden).
 * Returns JSON error response when an authenticated user tries to access a resource without sufficient permissions.
 * Used by Spring Security when user is authenticated but lacks required role or permission.
 */
@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Called when an authenticated user attempts to access a resource without sufficient permissions.
     * Returns 403 FORBIDDEN status with JSON error message.
     */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException)
            throws IOException, ServletException {
        writeError(response, HttpStatus.FORBIDDEN.value(), "FORBIDDEN",
                "You do not have permission to access this resource.");
    }

    /**
     * Write error response as JSON.
     */
    private void writeError(HttpServletResponse response, int status, String code, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write(objectMapper.writeValueAsString(Map.of("code", code, "message", message)));
    }
}

