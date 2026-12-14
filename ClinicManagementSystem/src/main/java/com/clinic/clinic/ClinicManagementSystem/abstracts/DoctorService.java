package com.clinic.clinic.ClinicManagementSystem.abstracts;

import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.CreateDoctor;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.DoctorResponse;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.UpdateDoctor;
import com.clinic.clinic.ClinicManagementSystem.models.Doctor;

import java.util.List;
import java.util.UUID;

public interface DoctorService {
    List<DoctorResponse> getAllDoctors();
    DoctorResponse getDoctorById(UUID doctorId);
    DoctorResponse createDoctor(CreateDoctor doctor);
    DoctorResponse updateDoctor(UUID doctorId, UpdateDoctor doctor);
    void deleteDoctor(UUID doctorId);
}

