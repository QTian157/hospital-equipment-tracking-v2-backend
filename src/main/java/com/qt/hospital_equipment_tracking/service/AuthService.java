package com.qt.hospital_equipment_tracking.service;

import com.qt.hospital_equipment_tracking.dto.request.LoginRequest;
import com.qt.hospital_equipment_tracking.dto.request.RegisterRequest;
import com.qt.hospital_equipment_tracking.dto.response.AuthResponse;
import com.qt.hospital_equipment_tracking.dto.response.RegisterResponse;
import com.qt.hospital_equipment_tracking.exception.BadRequestException;
import com.qt.hospital_equipment_tracking.exception.DuplicateResourceException;
import com.qt.hospital_equipment_tracking.model.UserAccount;
import com.qt.hospital_equipment_tracking.model.enums.UserRole;
import com.qt.hospital_equipment_tracking.repository.UserAccountRepository;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        // 1. Validate username
        if (userAccountRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already exists");
        }

        // 2. Validate password length
        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadRequestException("Password must not exceed 72 bytes");
        }

        // 3. Encode password
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        // 4. Create user account
        UserAccount user = new UserAccount(
                request.getUsername(),
                encodedPassword,
                UserRole.GUEST,
                true,
                null
        );

        // 5. Save user account
        userAccountRepository.save(user);

        // 6. Return response
        return new RegisterResponse("Registration successful");
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        // 1. Authenticate user
        Authentication authentication = authenticate(request);

        // 2. Load user account
        UserAccount user = userAccountRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        // 3. Generate JWT
        String token = jwtService.generateToken(user.getUsername());

        // 4. Return response
        return new AuthResponse(
                token,
                user.getUsername(),
                user.getUserRole(),
                "Login successful"
        );
    }

    // Helper method to authenticate username and password
    private Authentication authenticate(LoginRequest request) {

        return authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
    }
}