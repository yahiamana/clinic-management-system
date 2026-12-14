package com.clinic.clinic.ClinicManagementSystem.abstracts;

import com.clinic.clinic.ClinicManagementSystem.dtos.Appointment.AppointmentResponse;
import com.clinic.clinic.ClinicManagementSystem.dtos.Appointment.CreateAppointment;
import com.clinic.clinic.ClinicManagementSystem.dtos.Appointment.UpdateAppointment;
import com.clinic.clinic.ClinicManagementSystem.models.Appointment;
import com.clinic.clinic.ClinicManagementSystem.models.User;

import java.util.List;
import java.util.UUID;

public interface AppointmentService {
    List<AppointmentResponse> getAllAppointments();                      // admin only
    List<AppointmentResponse> getMyAppointments(User currentUser);
    AppointmentResponse getAppointmentById(UUID id, User currentUser);
    AppointmentResponse createAppointment(CreateAppointment request, User currentUser);
    AppointmentResponse updateAppointment(UUID id, UpdateAppointment request, User currentUser);
    void deleteAppointment(UUID id, User currentUser);
}
