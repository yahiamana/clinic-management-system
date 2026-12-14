package com.clinic.clinic.ClinicManagementSystem.dtos;

import jakarta.validation.constraints.Size;

public record UpdateMedicalRecord(
        @Size(max = 1000)
        String chiefComplaint,

        @Size(max = 3000)
        String symptoms,

        @Size(max = 3000)
        String clinicalObservation,

        @Size(max = 3000)
        String diagnosis,

        @Size(max = 5000)
        String clinicalNotes,

        @Size(max = 3000)
        String treatmentPlan
) {
}
