package com.clinic.clinic.ClinicManagementSystem.abstracts;

import com.clinic.clinic.ClinicManagementSystem.dtos.CreateMedicalRecord;
import com.clinic.clinic.ClinicManagementSystem.dtos.UpdateMedicalRecord;
import com.clinic.clinic.ClinicManagementSystem.models.MedicalRecord;

import java.util.List;
import java.util.UUID;

public interface MedicalRecordService {
    List<MedicalRecord> getAllMedicalRecords();
    MedicalRecord getMedicalRecordById(UUID medicalRecordId);
    MedicalRecord createMedicalRecord(CreateMedicalRecord request);
    MedicalRecord updateMedicalRecord(UUID medicalRecordId,UpdateMedicalRecord request);
    void deleteMedicalRecord(UUID medicalRecordId);
}
