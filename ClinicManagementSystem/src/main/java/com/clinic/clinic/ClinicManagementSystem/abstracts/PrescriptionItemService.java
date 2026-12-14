package com.clinic.clinic.ClinicManagementSystem.abstracts;

import com.clinic.clinic.ClinicManagementSystem.dtos.prescription.CreatePrescriptionItem;
import com.clinic.clinic.ClinicManagementSystem.dtos.prescription.UpdatePrescriptionItem;
import com.clinic.clinic.ClinicManagementSystem.models.PrescriptionItem;

import java.util.List;
import java.util.UUID;

public interface PrescriptionItemService {
    PrescriptionItem createPrescriptionItem(

            CreatePrescriptionItem request
    );

    PrescriptionItem updatePrescriptionItem(
            UUID prescriptionItemId,
            UpdatePrescriptionItem request
    );

    void deletePrescriptionItem(UUID prescriptionItemId);

    PrescriptionItem getPrescriptionItemById(UUID prescriptionItemId);

    List<PrescriptionItem> getItemsByPrescription(UUID prescriptionId);
}
