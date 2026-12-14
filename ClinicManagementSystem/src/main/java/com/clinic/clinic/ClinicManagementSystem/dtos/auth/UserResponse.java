package com.clinic.clinic.ClinicManagementSystem.dtos.auth;

import com.clinic.clinic.ClinicManagementSystem.models.enums.Role;

import java.util.UUID;

public record UserResponse(
        UUID id,

        String fullName,

        String email,

        String phone,

        Role role
) {
}
