
package com.clinic.clinic.ClinicManagementSystem.controllers.doctor;
import com.clinic.clinic.ClinicManagementSystem.abstracts.DoctorScheduleService;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.CreateDoctorSchedule;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.UpdateDoctorSchedule;
import com.clinic.clinic.ClinicManagementSystem.models.DoctorSchedule;


import com.clinic.clinic.ClinicManagementSystem.models.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/doctor/doctorschedule")
public class DoctorScheduleController {

    private final DoctorScheduleService doctorScheduleService;

    public DoctorScheduleController(DoctorScheduleService doctorScheduleService) {
        this.doctorScheduleService = doctorScheduleService;
    }

    @GetMapping
    public ResponseEntity<List<DoctorSchedule>> getMySchedules(
            @AuthenticationPrincipal User user
    ) {
        UUID userId = user.getId();

        List<DoctorSchedule> schedules =
                doctorScheduleService.getMySchedules(userId);

        return ResponseEntity.ok(schedules);
    }

    @GetMapping("/{scheduleId}")
    public ResponseEntity<DoctorSchedule> getMyScheduleById(
            @PathVariable UUID scheduleId,
            @AuthenticationPrincipal User user
    ) {
        UUID userId = user.getId();

        DoctorSchedule schedule =
                doctorScheduleService.getMyScheduleById(scheduleId, userId);

        return ResponseEntity.ok(schedule);
    }

    @PostMapping
    public ResponseEntity<DoctorSchedule> createSchedule(
            @RequestBody @Valid CreateDoctorSchedule request,
            @AuthenticationPrincipal User user
    ) {
        UUID userId = user.getId();

        DoctorSchedule schedule =
                doctorScheduleService.createSchedule(userId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(schedule);
    }

    @PutMapping("/{scheduleId}")
    public ResponseEntity<DoctorSchedule> updateSchedule(
            @PathVariable UUID scheduleId,
            @RequestBody @Valid UpdateDoctorSchedule request,
            @AuthenticationPrincipal User user
    ) {
        UUID userId = user.getId();

        DoctorSchedule schedule =
                doctorScheduleService.updateSchedule(scheduleId, userId, request);

        return ResponseEntity.ok(schedule);
    }

    @DeleteMapping("/{scheduleId}")
    public ResponseEntity<Void> deleteSchedule(
            @PathVariable UUID scheduleId,
            @AuthenticationPrincipal User user
    ) {
        UUID userId = user.getId();

        doctorScheduleService.deleteSchedule(scheduleId, userId);

        return ResponseEntity.noContent().build();
    }
}
