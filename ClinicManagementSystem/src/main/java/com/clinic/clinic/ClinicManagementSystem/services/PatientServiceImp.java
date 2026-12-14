package com.clinic.clinic.ClinicManagementSystem.services;

import com.clinic.clinic.ClinicManagementSystem.abstracts.PatientService;
import com.clinic.clinic.ClinicManagementSystem.dtos.patient.UpdatePatient;
import com.clinic.clinic.ClinicManagementSystem.models.Patient;
import com.clinic.clinic.ClinicManagementSystem.repositories.PatientRepo;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class PatientServiceImp implements PatientService {
    private final PatientRepo patientRepo;

    public PatientServiceImp(PatientRepo patientRepo){
        this.patientRepo=patientRepo;

    }
    @Override
    public Patient getPatientById(UUID patientId) {
        return patientRepo.findById(patientId).orElseThrow(()->new ResponseStatusException(
                HttpStatus.NOT_FOUND,"not found"
        ));
    }

    @Override
    public Patient getPatientByUserId(UUID userId) {
       return  patientRepo.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Patient profile not found"
                ));
    }

    @Override
    public List<Patient> getAllPatients() {
        return patientRepo.findAll();
    }

    @Override
    @Transactional
    public Patient updatePatient(UUID patientId, UpdatePatient request) {
        Patient patient = getPatientById(patientId);
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setGender(request.gender());
        return patientRepo.save(patient);
    }

    @Override
    @Transactional
    public void deletePatient(UUID patientId) {
       Patient patient= getPatientById(patientId);
        patientRepo.delete(patient);

    }
}
