package com.qt.hospital_equipment_tracking.service.support;

import com.qt.hospital_equipment_tracking.model.UserAccount;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserProvider {

    public UserAccount getCurrentUser() {
        // TODO: Implement after Spring Security setup
        throw new UnsupportedOperationException(
                "Authentication is not implemented yet");
    }
}