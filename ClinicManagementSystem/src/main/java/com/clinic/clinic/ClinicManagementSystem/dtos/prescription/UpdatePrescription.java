package com.clinic.clinic.ClinicManagementSystem.dtos.prescription;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdatePrescription(
        @NotEmpty
        @Size(min = 1, max = 30)
        List<@Valid UpdatePrescriptionItem> items
) {
}
