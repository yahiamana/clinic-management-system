package com.clinic.clinic.ClinicManagementSystem.repositories;

import com.clinic.clinic.ClinicManagementSystem.models.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Repository
public interface MedicalRecordRepo extends JpaRepository<MedicalRecord, UUID> {
    boolean existsByAppointmentId(UUID appointmentId);


    Optional<MedicalRecord> findByAppointmentId(UUID appointmentId);


    List<MedicalRecord> findByAppointmentPatientId(UUID patientId);


    List<MedicalRecord> findByAppointmentDoctorId(UUID doctorId);
}
