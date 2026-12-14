package com.clinic.clinic.ClinicManagementSystem.repositories;

import com.clinic.clinic.ClinicManagementSystem.models.DoctorTimeOff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface DoctorTimeOffRepo extends JpaRepository<DoctorTimeOff, UUID> {

    // Check whether a new time-off period overlaps an existing one


    // Check for overlapping periods while excluding the current record (update)
    boolean existsByDoctor_IdAndIdNotAndStartTimeLessThanAndEndTimeGreaterThan(
            UUID doctorId,
            UUID timeOffId,
            LocalDateTime endTime,
            LocalDateTime startTime
    );
    boolean existsByDoctor_IdAndStartTimeLessThanAndEndTimeGreaterThan(
            UUID doctorId,
            LocalDateTime endTime,
            LocalDateTime startTime
    );
    // Get all time-off periods belonging to a doctor
    List<DoctorTimeOff> findByDoctor_Id(UUID doctorId);

    // Get time-off periods overlapping a specified interval
    List<DoctorTimeOff> findByDoctor_IdAndStartTimeLessThanAndEndTimeGreaterThan(
            UUID doctorId,
            LocalDateTime endTime,
            LocalDateTime startTime
    );
}