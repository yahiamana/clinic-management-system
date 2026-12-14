package com.clinic.clinic.ClinicManagementSystem.abstracts;

import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.CreateDoctorTimeOff;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.UpdateDoctorTimeOff;
import com.clinic.clinic.ClinicManagementSystem.models.DoctorTimeOff;

import java.util.List;
import java.util.UUID;

public interface DoctorTimeOffService {
    // Create
    DoctorTimeOff createTimeOff(
            CreateDoctorTimeOff request
    );

    // Update
    DoctorTimeOff updateTimeOff(
            UUID timeOffId,
            UpdateDoctorTimeOff request
    );

    // Delete / Cancel
    void deleteTimeOff(UUID timeOffId);

    // Get by ID
    DoctorTimeOff getTimeOffById(UUID timeOffId);

    // Get all
    List<DoctorTimeOff> getAllTimeOffs();

    // Get by doctor
    List<DoctorTimeOff> getTimeOffsByDoctor(UUID doctorId);

    // Get overlapping time offs within a period
    List<DoctorTimeOff> getTimeOffsByPeriod(
            UUID doctorId,
            java.time.LocalDateTime startAt,
            java.time.LocalDateTime endAt
    );
}
