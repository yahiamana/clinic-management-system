
package com.clinic.clinic.ClinicManagementSystem.abstracts;

import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.CreateDoctorSchedule;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.UpdateDoctorSchedule;
import com.clinic.clinic.ClinicManagementSystem.models.DoctorSchedule;

import java.util.List;
import java.util.UUID;

public interface DoctorScheduleService {

    List<DoctorSchedule> getMySchedules(UUID userId);

    DoctorSchedule getMyScheduleById(
            UUID scheduleId,
            UUID userId
    );

    DoctorSchedule createSchedule(
            UUID userId,
            CreateDoctorSchedule request
    );

    DoctorSchedule updateSchedule(
            UUID scheduleId,
            UUID userId,
            UpdateDoctorSchedule request
    );

    void deleteSchedule(
            UUID scheduleId,
            UUID userId
    );
}
