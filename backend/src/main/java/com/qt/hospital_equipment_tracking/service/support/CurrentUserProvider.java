package com.qt.hospital_equipment_tracking.service.support;

import com.qt.hospital_equipment_tracking.model.UserAccount;
import com.qt.hospital_equipment_tracking.repository.UserAccountRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserProvider {

    private final UserAccountRepository userAccountRepository;

    public CurrentUserProvider(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    // Retrieve the currently authenticated user account.
    public UserAccount getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            throw new BadCredentialsException(
                    "Authentication is required");
        }

        String username = authentication.getName();

        return userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("Authenticated user account not found"));
    }
}