package com.clinic.clinic.ClinicManagementSystem.controllers;

import com.clinic.clinic.ClinicManagementSystem.abstracts.AppointmentService;
import com.clinic.clinic.ClinicManagementSystem.dtos.Appointment.AppointmentResponse;
import com.clinic.clinic.ClinicManagementSystem.dtos.Appointment.CreateAppointment;
import com.clinic.clinic.ClinicManagementSystem.dtos.Appointment.UpdateAppointment;
import com.clinic.clinic.ClinicManagementSystem.models.Appointment;
import com.clinic.clinic.ClinicManagementSystem.models.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {
    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    List<AppointmentResponse> getAll() {
        return appointmentService.getAllAppointments();
    }

    @GetMapping("/my")
    List<AppointmentResponse> getMine(@AuthenticationPrincipal User user) {
        return appointmentService.getMyAppointments(user);
    }

    @GetMapping("/{id}")
    AppointmentResponse getById(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        return appointmentService.getAppointmentById(id, user);
    }

    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    ResponseEntity<AppointmentResponse> create(@RequestBody @Valid CreateAppointment request,
                                               @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appointmentService.createAppointment(request, user));
    }

    @PutMapping("/{id}")
    AppointmentResponse update(@PathVariable UUID id,
                               @RequestBody @Valid UpdateAppointment request,
                               @AuthenticationPrincipal User user) {
        return appointmentService.updateAppointment(id, request, user);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> cancel(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        appointmentService.deleteAppointment(id, user);
        return ResponseEntity.noContent().build();
    }
}