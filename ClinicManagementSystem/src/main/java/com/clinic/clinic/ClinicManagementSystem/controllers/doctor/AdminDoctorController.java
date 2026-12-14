
package com.clinic.clinic.ClinicManagementSystem.controllers.doctor;

import com.clinic.clinic.ClinicManagementSystem.abstracts.DoctorService;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.CreateDoctor;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.UpdateDoctor;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.DoctorResponse;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/doctors")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDoctorController {

    private final DoctorService doctorService;

    public AdminDoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    public ResponseEntity<List<DoctorResponse>> getAllDoctors() {

        List<DoctorResponse> doctors = doctorService.getAllDoctors();

        return ResponseEntity.ok(doctors);
    }

    @GetMapping("/{doctorId}")
    public ResponseEntity<DoctorResponse> getDoctorById(
            @PathVariable UUID doctorId
    ) {

        DoctorResponse doctor = doctorService.getDoctorById(doctorId);

        return ResponseEntity.ok(doctor);
    }

    @PostMapping
    public ResponseEntity<DoctorResponse> createDoctor(
            @RequestBody @Valid CreateDoctor doctor
    ) {

        DoctorResponse createdDoctor = doctorService.createDoctor(doctor);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdDoctor);
    }

    @PutMapping("/{doctorId}")
    public ResponseEntity<DoctorResponse> updateDoctor(
            @PathVariable UUID doctorId,
            @RequestBody @Valid UpdateDoctor doctor
    ) {

        DoctorResponse updatedDoctor =
                doctorService.updateDoctor(doctorId, doctor);

        return ResponseEntity.ok(updatedDoctor);
    }

    @DeleteMapping("/{doctorId}")
    public ResponseEntity<Void> deleteDoctor(
            @PathVariable UUID doctorId
    ) {

        doctorService.deleteDoctor(doctorId);

        return ResponseEntity.noContent().build();
    }
}
