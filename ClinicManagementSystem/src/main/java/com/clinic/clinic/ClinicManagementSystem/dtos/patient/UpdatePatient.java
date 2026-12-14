package com.clinic.clinic.ClinicManagementSystem.dtos.patient;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UpdatePatient(
        @NotNull
        @Past
        LocalDate dateOfBirth,

        @NotNull
        @Pattern(
                regexp = "MALE|FEMALE",
                message = "Gender must be MALE or FEMALE"
        )
        String gender
) {
}
