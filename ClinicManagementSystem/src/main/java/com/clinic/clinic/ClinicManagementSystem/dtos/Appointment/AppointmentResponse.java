package com.clinic.clinic.ClinicManagementSystem.dtos.Appointment;

import com.clinic.clinic.ClinicManagementSystem.models.Appointment;
import com.clinic.clinic.ClinicManagementSystem.models.enums.AppointmentStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record AppointmentResponse(
        UUID id, UUID patientId, String patientName,
        UUID doctorId, String doctorName,
        LocalDateTime startTime, LocalDateTime endTime,
        AppointmentStatus status, String reason
) {
    public static AppointmentResponse from(Appointment a) {
        return new AppointmentResponse(
                a.getId(),
                a.getPatient().getId(), a.getPatient().getUser().getFullName(),
                a.getDoctor().getId(), a.getDoctor().getUser().getFullName(),
                a.getStartTime(), a.getEndTime(),
                a.getAppointmentStatus(), a.getReason());
    }
}
