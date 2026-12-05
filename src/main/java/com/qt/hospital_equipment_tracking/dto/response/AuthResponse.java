package com.qt.hospital_equipment_tracking.dto.response;

import com.qt.hospital_equipment_tracking.model.enums.UserRole;

public class AuthResponse {
    private String token;
    private String username;
    private UserRole userRole;
    private String message;

    public AuthResponse(String token, String username, UserRole userRole, String message) {
        this.token = token;
        this.username = username;
        this.userRole = userRole;
        this.message = message;
    }

    public String getToken() {
        return token;
    }

    public String getUsername() {
        return username;
    }

    public UserRole getUserRole() {
        return userRole;
    }

    public String getMessage() {
        return message;
    }
}
