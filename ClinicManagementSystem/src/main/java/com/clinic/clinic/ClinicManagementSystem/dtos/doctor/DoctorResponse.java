package com.clinic.clinic.ClinicManagementSystem.dtos.doctor;

import com.clinic.clinic.ClinicManagementSystem.models.Doctor;

import java.util.UUID;

public record DoctorResponse(
        UUID id, String fullName, String departmentName,
        Integer experienceYear, String bio
) {
    public static DoctorResponse from(Doctor doctor) {
        return new DoctorResponse(
                doctor.getId(),
                doctor.getUser().getFullName(),
                doctor.getDepartment().getName(),
                doctor.getExperienceYear(),
                doctor.getBio());
    }
}

