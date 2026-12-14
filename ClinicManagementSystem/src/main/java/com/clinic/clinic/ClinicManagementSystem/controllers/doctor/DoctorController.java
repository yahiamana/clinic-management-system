package com.clinic.clinic.ClinicManagementSystem.controllers.doctor;

import com.clinic.clinic.ClinicManagementSystem.abstracts.DoctorService;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.DoctorResponse;
import com.clinic.clinic.ClinicManagementSystem.models.Doctor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/doctors")
public class DoctorController {
    private final DoctorService doctorService;
    public DoctorController(DoctorService doctorService){
        this.doctorService=doctorService;
    }
    @GetMapping
    ResponseEntity<List<DoctorResponse>> getAllDoctors() {
        return  ResponseEntity.ok(doctorService.getAllDoctors());
    }
    @GetMapping("/{doctorId}")
    ResponseEntity<DoctorResponse> getDoctorById(@PathVariable UUID doctorId) {
        return ResponseEntity.ok(doctorService.getDoctorById(doctorId));
    }
}
