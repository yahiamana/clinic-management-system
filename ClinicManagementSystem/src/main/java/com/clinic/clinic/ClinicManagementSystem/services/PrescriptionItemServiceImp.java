package com.clinic.clinic.ClinicManagementSystem.services;

import com.clinic.clinic.ClinicManagementSystem.abstracts.PrescriptionItemService;
import com.clinic.clinic.ClinicManagementSystem.dtos.prescription.CreatePrescriptionItem;
import com.clinic.clinic.ClinicManagementSystem.dtos.prescription.UpdatePrescriptionItem;
import com.clinic.clinic.ClinicManagementSystem.models.PrescriptionItem;
import com.clinic.clinic.ClinicManagementSystem.repositories.PrescriptionItemRepo;
import com.clinic.clinic.ClinicManagementSystem.repositories.PrescriptionRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class PrescriptionItemServiceImp implements PrescriptionItemService {
    private final PrescriptionItemRepo prescriptionItemRepo;
    private final PrescriptionRepo prescriptionRepo;
    public PrescriptionItemServiceImp(PrescriptionItemRepo prescriptionItemRepo,PrescriptionRepo prescriptionRepo){
        this.prescriptionItemRepo=prescriptionItemRepo;
        this.prescriptionRepo=prescriptionRepo;
    }
    @Override
    @Transactional
    public PrescriptionItem createPrescriptionItem(CreatePrescriptionItem request) {
        PrescriptionItem prescriptionItem = new PrescriptionItem();
        prescriptionItem.setMedicationName(request.medicationName());
        prescriptionItem.setStrength(request.strength());
        prescriptionItem.setDosage(request.dosage());
        prescriptionItem.setRoute(request.route());
        prescriptionItem.setFrequency(request.frequency());
        prescriptionItem.setDuration(request.duration());
        prescriptionItem.setQuantity(request.quantity());
        prescriptionItem.setInstructions(request.instructions());
        return prescriptionItemRepo.save(prescriptionItem);
    }

    @Override
    @Transactional
    public PrescriptionItem updatePrescriptionItem(UUID prescriptionItemId, UpdatePrescriptionItem request) {
        PrescriptionItem prescriptionItem = getPrescriptionItemById(prescriptionItemId);
        prescriptionItem.setMedicationName(request.medicationName());
        prescriptionItem.setStrength(request.strength());
        prescriptionItem.setDosage(request.dosage());
        prescriptionItem.setRoute(request.route());
        prescriptionItem.setFrequency(request.frequency());
        prescriptionItem.setDuration(request.duration());
        prescriptionItem.setQuantity(request.quantity());
        prescriptionItem.setInstructions(request.instructions());

        return prescriptionItemRepo.save(prescriptionItem);
    }

    @Override
    public void deletePrescriptionItem(UUID prescriptionItemId) {
        PrescriptionItem prescriptionItem = getPrescriptionItemById(prescriptionItemId);
        prescriptionItemRepo.delete(prescriptionItem);
    }

    @Override
    public PrescriptionItem getPrescriptionItemById(UUID prescriptionItemId) {
        return prescriptionItemRepo.findById(prescriptionItemId).orElseThrow(()-> new  ResponseStatusException(
                HttpStatus.NOT_FOUND,"not found"
        ));
    }

    @Override
    public List<PrescriptionItem> getItemsByPrescription(UUID prescriptionId) {
        prescriptionRepo.findById(prescriptionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Prescription not found"
                ));

        return prescriptionItemRepo.findByPrescriptionId(prescriptionId);
    }
}
