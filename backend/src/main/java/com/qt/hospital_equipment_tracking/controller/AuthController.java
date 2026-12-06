package com.qt.hospital_equipment_tracking.controller;

import com.qt.hospital_equipment_tracking.dto.request.LoginRequest;
import com.qt.hospital_equipment_tracking.dto.request.RegisterRequest;
import com.qt.hospital_equipment_tracking.dto.response.AuthResponse;
import com.qt.hospital_equipment_tracking.dto.response.RegisterResponse;
import com.qt.hospital_equipment_tracking.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {

        RegisterResponse response = authService.register(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }
}