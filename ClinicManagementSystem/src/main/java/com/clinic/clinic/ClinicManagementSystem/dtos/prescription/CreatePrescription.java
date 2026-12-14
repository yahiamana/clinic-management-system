package com.clinic.clinic.ClinicManagementSystem.dtos.prescription;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CreatePrescription(
        @NotNull
        UUID medicalRecordId,

        @NotEmpty
        @Size(min = 1, max = 30)
        List<@Valid CreatePrescriptionItem> items
) {
}
