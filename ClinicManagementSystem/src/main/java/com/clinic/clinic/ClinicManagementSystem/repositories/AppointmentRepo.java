package com.clinic.clinic.ClinicManagementSystem.repositories;

import com.clinic.clinic.ClinicManagementSystem.models.Appointment;
import com.clinic.clinic.ClinicManagementSystem.models.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
@Repository
public interface AppointmentRepo extends JpaRepository<Appointment, UUID> {
    boolean existsByDoctorIdAndAppointmentStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
            UUID doctorId,
            List<AppointmentStatus> statuses,
            LocalDateTime endTime,
            LocalDateTime startTime
    );

    boolean existsByDoctorIdAndIdNotAndAppointmentStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
            UUID doctorId,
            UUID appointmentId,
            List<AppointmentStatus> statuses,
            LocalDateTime endTime,
            LocalDateTime startTime
    );

    boolean existsByPatientIdAndAppointmentStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
            UUID patientId,
            List<AppointmentStatus> statuses,
            LocalDateTime endTime,
            LocalDateTime startTime
    );

    boolean existsByPatientIdAndIdNotAndAppointmentStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
            UUID patientId,
            UUID appointmentId,
            List<AppointmentStatus> statuses,
            LocalDateTime endTime,
            LocalDateTime startTime
    );
    @EntityGraph(attributePaths = {"patient.user", "doctor.user"})
    List<Appointment> findByPatientUserIdOrderByStartTimeDesc(UUID userId);

    @EntityGraph(attributePaths = {"patient.user", "doctor.user"})
    List<Appointment> findByDoctorUserIdOrderByStartTimeDesc(UUID userId);
}
