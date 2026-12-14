package com.clinic.clinic.ClinicManagementSystem.dtos.deparments;

import jakarta.validation.constraints.NotBlank;

public record UpdateDepartment (
        @NotBlank
        String name,

        @NotBlank
        String slug,

        @NotBlank
        String description
){
}
