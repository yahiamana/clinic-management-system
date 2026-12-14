package com.clinic.clinic.ClinicManagementSystem.abstracts;

import com.clinic.clinic.ClinicManagementSystem.dtos.patient.UpdatePatient;
import com.clinic.clinic.ClinicManagementSystem.models.Patient;

import java.util.List;
import java.util.UUID;

public interface PatientService {
    Patient getPatientById(UUID patientId);
    Patient getPatientByUserId(UUID userId);
    List<Patient> getAllPatients();
    Patient updatePatient(UUID patientId, UpdatePatient patient);
    void deletePatient(UUID patientId);
}
