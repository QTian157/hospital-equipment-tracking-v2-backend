package com.qt.hospital_equipment_tracking.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qt.hospital_equipment_tracking.exception.ErrorObject;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Date;

@Component
public class CustomAccessDeniedHandler
        implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    public CustomAccessDeniedHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException)
            throws IOException {

        // 1. Create error response
        ErrorObject errorObject = new ErrorObject(
                HttpStatus.FORBIDDEN.value(),
                "You do not have permission to access this resource",
                new Date(),
                "FORBIDDEN",
                request.getRequestURI()
        );

        // 2. Set HTTP status and content type
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        // 3. Write error response as JSON
        objectMapper.writeValue(
                response.getOutputStream(),
                errorObject
        );
    }
}