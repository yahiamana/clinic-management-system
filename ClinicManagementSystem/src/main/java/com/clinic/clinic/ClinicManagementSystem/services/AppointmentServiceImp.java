package com.clinic.clinic.ClinicManagementSystem.services;

import com.clinic.clinic.ClinicManagementSystem.abstracts.AppointmentService;
import com.clinic.clinic.ClinicManagementSystem.dtos.Appointment.AppointmentResponse;
import com.clinic.clinic.ClinicManagementSystem.dtos.Appointment.CreateAppointment;
import com.clinic.clinic.ClinicManagementSystem.dtos.Appointment.UpdateAppointment;
import com.clinic.clinic.ClinicManagementSystem.models.*;
import com.clinic.clinic.ClinicManagementSystem.models.enums.AppointmentStatus;
import com.clinic.clinic.ClinicManagementSystem.models.enums.Role;
import com.clinic.clinic.ClinicManagementSystem.repositories.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AppointmentServiceImp implements AppointmentService {
    private final AppointmentRepo appointmentRepo;
    private final PatientRepo patientRepo;
    private final DoctorRepo doctorRepo;
    private final DoctorTimeOffRepo doctorTimeOffRepo;
    private final DoctorScheduleRepo doctorScheduleRepo;
    public AppointmentServiceImp(AppointmentRepo appointmentRepo ,
                                 DoctorRepo doctorRepo,
                                 PatientRepo patientRepo,
                                 DoctorTimeOffRepo doctorTimeOffRepo,DoctorScheduleRepo doctorScheduleRepo){
        this.appointmentRepo=appointmentRepo;
        this.doctorRepo=doctorRepo;
        this.patientRepo=patientRepo;
        this.doctorTimeOffRepo=doctorTimeOffRepo;
        this.doctorScheduleRepo=doctorScheduleRepo;
    }
    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAllAppointments() {
        return appointmentRepo.findAll().stream().map(AppointmentResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getMyAppointments(User currentUser) {
        List<Appointment> list = switch (currentUser.getRole()) {
            case PATIENT -> appointmentRepo.findByPatientUserIdOrderByStartTimeDesc(currentUser.getId());
            case DOCTOR  -> appointmentRepo.findByDoctorUserIdOrderByStartTimeDesc(currentUser.getId());
            case ADMIN   -> appointmentRepo.findAll();
        };
        return list.stream().map(AppointmentResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AppointmentResponse getAppointmentById(UUID id, User currentUser) {
        Appointment appointment = findOrThrow(id);
        assertCanView(appointment, currentUser);
        return AppointmentResponse.from(appointment);
    }

    @Override
    @Transactional
    public AppointmentResponse createAppointment(CreateAppointment request, User currentUser) {
        Patient patient = patientRepo.findByUserId(currentUser.getId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient profile not found"));
        Doctor doctor = doctorRepo.findById(request.doctorId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));

        validatePeriod(request.startTime(), request.endTime());
        validateFuture(request.startTime());
        validateDoctorWorkingHours(doctor.getId(), request.startTime(), request.endTime()); // fix 6
        validateDoctorAvailability(doctor.getId(), request.startTime(), request.endTime());
        validatePatientAvailability(patient.getId(), request.startTime(), request.endTime());

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setStartTime(request.startTime());
        appointment.setEndTime(request.endTime());
        appointment.setAppointmentStatus(AppointmentStatus.PENDING);
        appointment.setReason(request.reason());
        return AppointmentResponse.from(appointmentRepo.save(appointment));
    }

    @Override
    @Transactional
    public AppointmentResponse updateAppointment(UUID id, UpdateAppointment request, User currentUser) {
        Appointment appointment = findOrThrow(id);
        assertCanModify(appointment, currentUser);
        if (isFinalStatus(appointment.getAppointmentStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This appointment cannot be updated");
        }

        validatePeriod(request.startTime(), request.endTime());
        validateFuture(request.startTime());
        validateDoctorWorkingHours(appointment.getDoctor().getId(), request.startTime(), request.endTime());
        validateDoctorAvailability(appointment.getDoctor().getId(), request.startTime(), request.endTime(), id);
        validatePatientAvailability(appointment.getPatient().getId(), request.startTime(), request.endTime(), id);

        boolean rescheduled = !appointment.getStartTime().equals(request.startTime())
                || !appointment.getEndTime().equals(request.endTime());

        appointment.setStartTime(request.startTime());
        appointment.setEndTime(request.endTime());
        appointment.setReason(request.reason());
        if (rescheduled) {
            appointment.setAppointmentStatus(AppointmentStatus.PENDING);
        }
        return AppointmentResponse.from(appointmentRepo.save(appointment));
    }

    @Override
    @Transactional
    public void deleteAppointment(UUID id, User currentUser) {
        Appointment appointment = findOrThrow(id);
        assertCanModify(appointment, currentUser);
        if (isFinalStatus(appointment.getAppointmentStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This appointment cannot be cancelled");
        }
        appointment.setAppointmentStatus(AppointmentStatus.CANCELLED);
        appointmentRepo.save(appointment);
    }

    // ---------- helpers ----------
    private Appointment findOrThrow(UUID id) {
        return appointmentRepo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
    }

    private boolean isOwnerPatient(Appointment a, User u) {
        return a.getPatient().getUser().getId().equals(u.getId());
    }

    private boolean isAssignedDoctor(Appointment a, User u) {
        return a.getDoctor().getUser().getId().equals(u.getId());
    }

    /** Admin, the patient who owns it, or the assigned doctor. */
    private void assertCanView(Appointment a, User u) {
        if (u.getRole() == Role.ADMIN || isOwnerPatient(a, u) || isAssignedDoctor(a, u)) return;
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot access this appointment");
    }

    /** Only admin or the owning patient may reschedule/cancel. */
    private void assertCanModify(Appointment a, User u) {
        if (u.getRole() == Role.ADMIN || isOwnerPatient(a, u)) return;
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot modify this appointment");
    }
    // ---------- validation helpers (unchanged from your original code) ----------

    private void validatePeriod(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null || !startTime.isBefore(endTime)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid appointment period");
        }
    }

    private void validateFuture(LocalDateTime startTime) {
        if (!startTime.isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Appointment must be in the future");
        }
    }

    private void validateDoctorAvailability(UUID doctorId, LocalDateTime startTime, LocalDateTime endTime) {
        validateDoctorAvailability(doctorId, startTime, endTime, null);
    }

    private void validateDoctorAvailability(UUID doctorId, LocalDateTime startTime,
                                            LocalDateTime endTime, UUID excludedAppointmentId) {
        boolean overlapping;
        if (excludedAppointmentId == null) {
            overlapping = appointmentRepo
                    .existsByDoctorIdAndAppointmentStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
                            doctorId, blockingStatuses(), endTime, startTime);
        } else {
            overlapping = appointmentRepo
                    .existsByDoctorIdAndIdNotAndAppointmentStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
                            doctorId, excludedAppointmentId, blockingStatuses(), endTime, startTime);
        }
        if (overlapping) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Doctor already has an appointment during this period");
        }
    }

    private void validatePatientAvailability(UUID patientId, LocalDateTime startTime, LocalDateTime endTime) {
        validatePatientAvailability(patientId, startTime, endTime, null);
    }

    private void validatePatientAvailability(UUID patientId, LocalDateTime startTime,
                                             LocalDateTime endTime, UUID excludedAppointmentId) {
        boolean overlapping;
        if (excludedAppointmentId == null) {
            overlapping = appointmentRepo
                    .existsByPatientIdAndAppointmentStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
                            patientId, blockingStatuses(), endTime, startTime);
        } else {
            overlapping = appointmentRepo
                    .existsByPatientIdAndIdNotAndAppointmentStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
                            patientId, excludedAppointmentId, blockingStatuses(), endTime, startTime);
        }
        if (overlapping) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Patient already has an appointment during this period");
        }
    }

    private List<AppointmentStatus> blockingStatuses() {
        return List.of(
                AppointmentStatus.PENDING,
                AppointmentStatus.CONFIRMED,
                AppointmentStatus.CHECKED_IN,
                AppointmentStatus.IN_PROGRESS);
    }

    private boolean isFinalStatus(AppointmentStatus status) {
        return status == AppointmentStatus.CANCELLED
                || status == AppointmentStatus.REJECTED
                || status == AppointmentStatus.COMPLETED
                || status == AppointmentStatus.NO_SHOW;
    }
    private void validateDoctorWorkingHours(
            UUID doctorId,
            LocalDateTime start,
            LocalDateTime end
    ) {

        // Appointment must not span two days
        if (!start.toLocalDate().equals(end.toLocalDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Appointment must start and end on the same day"
            );
        }

        // Convert Java DayOfWeek to your enum
        DayOfWeek day = DayOfWeek.valueOf(
                start.getDayOfWeek().name()
        );

        // Check doctor's working schedule
        boolean insideShift = doctorScheduleRepo
                .findByDoctorIdAndDayOfWeek(doctorId, day)
                .stream()
                .filter(DoctorSchedule::isActive)
                .anyMatch(s ->
                        !start.toLocalTime().isBefore(s.getStartTime())
                                && !end.toLocalTime().isAfter(s.getEndTime())
                );

        if (!insideShift) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Doctor does not work at this time"
            );
        }

        // Check doctor time off
        boolean onTimeOff =
                doctorTimeOffRepo
                        .existsByDoctor_IdAndStartTimeLessThanAndEndTimeGreaterThan(
                                doctorId,
                                end,
                                start
                        );

        if (onTimeOff) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Doctor is on time off during this period"
            );
        }
    }
}

