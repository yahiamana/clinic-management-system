package com.clinic.clinic.ClinicManagementSystem.dtos.doctor;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateDoctor (
        @NotNull
        UUID userId,

        @NotNull
        UUID departmentId,

        @NotBlank
        @Size(max = 100)
        String licenseNumber,

        @NotNull
        @Min(0)
        Integer experienceYear,

        @Size(max = 2000)
        String bio
){
}
