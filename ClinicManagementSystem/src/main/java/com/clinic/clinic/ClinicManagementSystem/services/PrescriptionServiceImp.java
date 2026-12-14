package com.clinic.clinic.ClinicManagementSystem.services;

import com.clinic.clinic.ClinicManagementSystem.abstracts.PrescriptionService;
import com.clinic.clinic.ClinicManagementSystem.dtos.prescription.CreatePrescription;
import com.clinic.clinic.ClinicManagementSystem.dtos.prescription.CreatePrescriptionItem;
import com.clinic.clinic.ClinicManagementSystem.dtos.prescription.UpdatePrescription;
import com.clinic.clinic.ClinicManagementSystem.dtos.prescription.UpdatePrescriptionItem;
import com.clinic.clinic.ClinicManagementSystem.models.MedicalRecord;
import com.clinic.clinic.ClinicManagementSystem.models.Prescription;
import com.clinic.clinic.ClinicManagementSystem.models.PrescriptionItem;
import com.clinic.clinic.ClinicManagementSystem.models.enums.PrescriptionStatus;
import com.clinic.clinic.ClinicManagementSystem.repositories.MedicalRecordRepo;
import com.clinic.clinic.ClinicManagementSystem.repositories.PrescriptionItemRepo;
import com.clinic.clinic.ClinicManagementSystem.repositories.PrescriptionRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class PrescriptionServiceImp implements PrescriptionService {
    private final PrescriptionRepo prescriptionRepo;
    private final MedicalRecordRepo medicalRecordRepo;
    private final PrescriptionItemRepo prescriptionItemRepo;
    public PrescriptionServiceImp(PrescriptionRepo prescriptionRepo,MedicalRecordRepo medicalRecordRepo,PrescriptionItemRepo prescriptionItemRepo){
        this.prescriptionRepo=prescriptionRepo;
        this.medicalRecordRepo=medicalRecordRepo;
        this.prescriptionItemRepo=prescriptionItemRepo;
    }

    @Override
    public List<Prescription> getAllPrescriptions() {
        return prescriptionRepo.findAll();
    }

    @Override
    public Prescription getPrescriptionById(UUID prescriptionId) {
        return prescriptionRepo.findById(prescriptionId).orElseThrow(()->new ResponseStatusException(
                HttpStatus.NOT_FOUND,"prescription not found"));
    }

    @Override
    public Prescription createPrescription(CreatePrescription request) {
        MedicalRecord medicalRecord = medicalRecordRepo.findById(request.medicalRecordId()).orElseThrow(
                ()->new ResponseStatusException(HttpStatus.NOT_FOUND,"not found")
        );
        boolean exists = prescriptionRepo
                .existsByMedicalRecordId(request.medicalRecordId());

        if (exists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A prescription already exists for this medical record"
            );
        }
        Prescription prescription = new Prescription();
        prescription.setMedicalRecord(medicalRecord);
        prescription.setStatus(PrescriptionStatus.DRAFT);
         prescriptionRepo.save(prescription);
        for (CreatePrescriptionItem itemRequest : request.items()) {

            PrescriptionItem item = new PrescriptionItem();

            item.setPrescription(prescription);
            item.setMedicationName(itemRequest.medicationName());
            item.setStrength(itemRequest.strength());
            item.setDosage(itemRequest.dosage());
            item.setRoute(itemRequest.route());
            item.setFrequency(itemRequest.frequency());
            item.setDuration(itemRequest.duration());
            item.setQuantity(itemRequest.quantity());
            item.setInstructions(itemRequest.instructions());

            prescriptionItemRepo.save(item);
        }
        return prescription;
    }

    @Override
    public Prescription updatePrescription(UUID prescriptionId, UpdatePrescription request) {
        Prescription prescription = getPrescriptionById(prescriptionId);

        validateDraft(prescription);

        // Remove the old items
        prescriptionItemRepo.deleteByPrescriptionId(prescriptionId);


        for (UpdatePrescriptionItem itemRequest : request.items()) {

            PrescriptionItem item = new PrescriptionItem();

            item.setPrescription(prescription);
            item.setMedicationName(itemRequest.medicationName());
            item.setStrength(itemRequest.strength());
            item.setDosage(itemRequest.dosage());
            item.setRoute(itemRequest.route());
            item.setFrequency(itemRequest.frequency());
            item.setDuration(itemRequest.duration());
            item.setQuantity(itemRequest.quantity());
            item.setInstructions(itemRequest.instructions());

            prescriptionItemRepo.save(item);
        }

        return prescription;
    }

    @Override
    public void deletePrescription(UUID prescriptionId) {
        Prescription prescription = getPrescriptionById(prescriptionId);

        validateDraft(prescription);

        prescriptionItemRepo.deleteByPrescriptionId(prescriptionId);

        prescriptionRepo.delete(prescription);

    }
    private void validateDraft(Prescription prescription) {

        if (prescription.getStatus() != PrescriptionStatus.DRAFT) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only draft prescriptions can be modified"
            );
        }
    }
}
