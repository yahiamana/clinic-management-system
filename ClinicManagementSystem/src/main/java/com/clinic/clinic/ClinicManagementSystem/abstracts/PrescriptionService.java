package com.clinic.clinic.ClinicManagementSystem.abstracts;

import com.clinic.clinic.ClinicManagementSystem.dtos.prescription.CreatePrescription;
import com.clinic.clinic.ClinicManagementSystem.dtos.prescription.UpdatePrescription;
import com.clinic.clinic.ClinicManagementSystem.models.Prescription;

import java.util.List;
import java.util.UUID;

public interface PrescriptionService {
    List<Prescription> getAllPrescriptions();
    Prescription getPrescriptionById(UUID prescriptionId);
    Prescription createPrescription(CreatePrescription request);
    Prescription updatePrescription(UUID prescriptionId ,UpdatePrescription request);
    void deletePrescription(UUID prescriptionId);
}
