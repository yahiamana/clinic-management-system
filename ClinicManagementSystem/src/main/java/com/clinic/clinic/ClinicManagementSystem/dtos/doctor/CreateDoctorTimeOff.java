package com.clinic.clinic.ClinicManagementSystem.dtos.doctor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public record CreateDoctorTimeOff(
        @NotNull
        UUID doctorId,

        @NotNull
        LocalDateTime startTime,

        @NotNull
        LocalDateTime endTime,

        @NotBlank
        @Size(max = 255)
        String reason
) {
}
