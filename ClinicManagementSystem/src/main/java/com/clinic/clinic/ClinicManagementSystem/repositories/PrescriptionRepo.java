package com.clinic.clinic.ClinicManagementSystem.repositories;

import com.clinic.clinic.ClinicManagementSystem.dtos.prescription.CreatePrescription;
import com.clinic.clinic.ClinicManagementSystem.models.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;
@Repository
public interface PrescriptionRepo extends JpaRepository<Prescription, UUID> {
    boolean existsByMedicalRecordId(UUID medicalRecordId);
}
