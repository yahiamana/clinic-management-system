package com.clinic.clinic.ClinicManagementSystem.dtos.Appointment;

import com.clinic.clinic.ClinicManagementSystem.models.enums.AppointmentStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateAppointmentStatus(
        @NotNull
        AppointmentStatus status
) {
}
