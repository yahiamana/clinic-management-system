package com.clinic.clinic.ClinicManagementSystem.repositories;

import com.clinic.clinic.ClinicManagementSystem.models.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;
@Repository
public interface PatientRepo extends JpaRepository<Patient, UUID> {

    Optional<Patient> findByUserId(UUID userId);


}
