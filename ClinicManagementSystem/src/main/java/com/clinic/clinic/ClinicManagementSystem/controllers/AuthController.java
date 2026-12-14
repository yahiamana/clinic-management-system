
package com.clinic.clinic.ClinicManagementSystem.controllers;

import com.clinic.clinic.ClinicManagementSystem.dtos.auth.AuthResponse;
import com.clinic.clinic.ClinicManagementSystem.dtos.auth.LoginRequest;
import com.clinic.clinic.ClinicManagementSystem.dtos.auth.RegisterRequest;
import com.clinic.clinic.ClinicManagementSystem.dtos.auth.UserResponse;
import com.clinic.clinic.ClinicManagementSystem.models.User;
import com.clinic.clinic.ClinicManagementSystem.services.AuthService;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public AuthResponse signUp(
            @RequestBody @Valid RegisterRequest request) {
        return authService.signUp(request);
    }

    @PostMapping("/login")
    public AuthResponse signIn(
            @RequestBody @Valid LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserResponse getCurrentUser(
            @AuthenticationPrincipal User user) {

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole()
        );
    }
}
