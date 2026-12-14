package com.clinic.clinic.ClinicManagementSystem.repositories;

import com.clinic.clinic.ClinicManagementSystem.models.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;
@Repository
public interface DoctorRepo extends JpaRepository<Doctor, UUID> {
    Optional<Doctor> findByUserId(UUID userId);

    boolean existsByLicenseNumber(String licenseNumber);

    boolean existsByLicenseNumberAndIdNot(
            String licenseNumber,
            UUID id
    );

    boolean existsByUserId(UUID userId);
}
