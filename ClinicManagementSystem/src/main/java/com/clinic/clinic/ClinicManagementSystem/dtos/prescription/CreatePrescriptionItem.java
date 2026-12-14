package com.clinic.clinic.ClinicManagementSystem.dtos.prescription;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreatePrescriptionItem(
        @NotBlank
        @Size(max = 150)
        String medicationName,

        @Size(max = 100)
        String strength,

        @NotBlank
        @Size(max = 150)
        String dosage,

        @NotBlank
        @Size(max = 100)
        String route,

        @NotBlank
        @Size(max = 100)
        String frequency,

        @NotBlank
        @Size(max = 100)
        String duration,

        @NotNull
        @Min(1)
        Integer quantity,

        @Size(max = 1000)
        String instructions
) {
}
