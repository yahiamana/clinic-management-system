
package com.clinic.clinic.ClinicManagementSystem.services;

import com.clinic.clinic.ClinicManagementSystem.abstracts.DoctorScheduleService;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.CreateDoctorSchedule;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.UpdateDoctorSchedule;
import com.clinic.clinic.ClinicManagementSystem.models.Doctor;
import com.clinic.clinic.ClinicManagementSystem.models.DoctorSchedule;
import com.clinic.clinic.ClinicManagementSystem.repositories.DoctorRepo;
import com.clinic.clinic.ClinicManagementSystem.repositories.DoctorScheduleRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class DoctorScheduleServiceImp implements DoctorScheduleService {

    private final DoctorScheduleRepo doctorScheduleRepo;
    private final DoctorRepo doctorRepo;

    public DoctorScheduleServiceImp(
            DoctorScheduleRepo doctorScheduleRepo,
            DoctorRepo doctorRepo
    ) {
        this.doctorScheduleRepo = doctorScheduleRepo;
        this.doctorRepo = doctorRepo;
    }

    // Get the Doctor profile associated with the authenticated User
    private Doctor getDoctorForUser(UUID userId) {
        return doctorRepo.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "No doctor profile is associated with this user"
                ));
    }

    // Get a schedule only if it belongs to the authenticated Doctor
    private DoctorSchedule getOwnedSchedule(UUID scheduleId, UUID userId) {

        DoctorSchedule schedule = doctorScheduleRepo.findById(scheduleId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Schedule not found"
                ));

        if (!schedule.getDoctor().getUser().getId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Schedule not found"
            );
        }

        return schedule;
    }

    // Get all schedules of the authenticated Doctor
    @Override
    @Transactional(readOnly = true)
    public List<DoctorSchedule> getMySchedules(UUID userId) {

        Doctor doctor = getDoctorForUser(userId);

        return doctorScheduleRepo.findByDoctorId(doctor.getId());
    }

    // Get one schedule belonging to the authenticated Doctor
    @Override
    @Transactional(readOnly = true)
    public DoctorSchedule getMyScheduleById(
            UUID scheduleId,
            UUID userId
    ) {
        return getOwnedSchedule(scheduleId, userId);
    }

    // Create a schedule for the authenticated Doctor
    @Override
    @Transactional
    public DoctorSchedule createSchedule(
            UUID userId,
            CreateDoctorSchedule request
    ) {

        Doctor doctor = getDoctorForUser(userId);

        // Validate working hours
        if (!request.startTime().isBefore(request.endTime())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start time must be before end time"
            );
        }

        // Validate slot duration
        if (request.slotDurationMinutes() < 5
                || request.slotDurationMinutes() > 240) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Slot duration must be between 5 and 240 minutes"
            );
        }

        // Check whether another schedule overlaps with this one
        boolean overlapping = doctorScheduleRepo
                .existsByDoctorIdAndDayOfWeekAndStartTimeLessThanAndEndTimeGreaterThan(
                        doctor.getId(),
                        request.dayOfWeek(),
                        request.endTime(),
                        request.startTime()
                );

        if (overlapping) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Schedule overlaps with an existing schedule"
            );
        }

        DoctorSchedule schedule = new DoctorSchedule();

        schedule.setDoctor(doctor);
        schedule.setDayOfWeek(request.dayOfWeek());
        schedule.setStartTime(request.startTime());
        schedule.setEndTime(request.endTime());
        schedule.setSlotDurationMinutes(request.slotDurationMinutes());

        return doctorScheduleRepo.save(schedule);
    }

    // Update a schedule belonging to the authenticated Doctor
    @Override
    @Transactional
    public DoctorSchedule updateSchedule(
            UUID scheduleId,
            UUID userId,
            UpdateDoctorSchedule request
    ) {

        // Verify ownership first
        DoctorSchedule schedule = getOwnedSchedule(scheduleId, userId);

        if (!request.startTime().isBefore(request.endTime())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start time must be before end time"
            );
        }

        if (request.slotDurationMinutes() < 5
                || request.slotDurationMinutes() > 240) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Slot duration must be between 5 and 240 minutes"
            );
        }

        // Check overlap, excluding the schedule being updated
        boolean overlapping = doctorScheduleRepo
                .existsByDoctorIdAndDayOfWeekAndIdNotAndStartTimeLessThanAndEndTimeGreaterThan(
                        schedule.getDoctor().getId(),
                        request.dayOfWeek(),
                        scheduleId,
                        request.endTime(),
                        request.startTime()
                );

        if (overlapping) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Schedule overlaps with an existing schedule"
            );
        }

        // Update only the schedule fields
        // Do not change its Doctor
        schedule.setDayOfWeek(request.dayOfWeek());
        schedule.setStartTime(request.startTime());
        schedule.setEndTime(request.endTime());
        schedule.setSlotDurationMinutes(request.slotDurationMinutes());

        return doctorScheduleRepo.save(schedule);
    }

    // Delete a schedule belonging to the authenticated Doctor
    @Override
    @Transactional
    public void deleteSchedule(UUID scheduleId, UUID userId) {

        DoctorSchedule schedule = getOwnedSchedule(scheduleId, userId);

        doctorScheduleRepo.delete(schedule);
    }


}
