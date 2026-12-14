package com.clinic.clinic.ClinicManagementSystem.repositories;

import com.clinic.clinic.ClinicManagementSystem.models.DoctorSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
@Repository
public interface DoctorScheduleRepo extends JpaRepository<DoctorSchedule, UUID> {
    List<DoctorSchedule> findByDoctorId(UUID doctorId);

    List<DoctorSchedule> findByDoctorIdAndDayOfWeek(
            UUID doctorId,
            DayOfWeek dayOfWeek
    );
    boolean existsByDoctorIdAndDayOfWeekAndStartTimeLessThanAndEndTimeGreaterThan(
            UUID doctorId,
            DayOfWeek dayOfWeek,
            LocalTime endTime,
            LocalTime startTime
    );

    boolean existsByDoctorIdAndDayOfWeekAndIdNotAndStartTimeLessThanAndEndTimeGreaterThan(
            UUID doctorId,
            DayOfWeek dayOfWeek,
            UUID scheduleId,
            LocalTime endTime,
            LocalTime startTime
    );

    boolean existsByDoctorIdAndDayOfWeek(
            UUID doctorId,
            DayOfWeek dayOfWeek
    );
}
