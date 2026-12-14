package com.clinic.clinic.ClinicManagementSystem.services;

import com.clinic.clinic.ClinicManagementSystem.abstracts.MedicalRecordService;
import com.clinic.clinic.ClinicManagementSystem.dtos.CreateMedicalRecord;
import com.clinic.clinic.ClinicManagementSystem.dtos.UpdateMedicalRecord;
import com.clinic.clinic.ClinicManagementSystem.models.Appointment;
import com.clinic.clinic.ClinicManagementSystem.models.MedicalRecord;
import com.clinic.clinic.ClinicManagementSystem.repositories.AppointmentRepo;
import com.clinic.clinic.ClinicManagementSystem.repositories.MedicalRecordRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class MedicalRecordServiceImp implements MedicalRecordService {
    private final MedicalRecordRepo medicalRecordRepo;
    private final AppointmentRepo appointmentRepo;
    public MedicalRecordServiceImp(AppointmentRepo appointmentRepo,MedicalRecordRepo medicalRecordRepo){
        this.appointmentRepo=appointmentRepo;
        this.medicalRecordRepo=medicalRecordRepo;
    }
    @Override
    @Transactional(readOnly = true)
    public List<MedicalRecord> getAllMedicalRecords() {
        return medicalRecordRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public MedicalRecord getMedicalRecordById(UUID medicalRecordId) {
        return medicalRecordRepo.findById(medicalRecordId).orElseThrow(()->new ResponseStatusException(
                HttpStatus.NOT_FOUND,"not found"
        ));
    }

    @Override
    @Transactional
    public MedicalRecord createMedicalRecord(CreateMedicalRecord request) {
        Appointment appointment = appointmentRepo.findById(request.appointmentId()).orElseThrow(
                ()->new ResponseStatusException(HttpStatus.NOT_FOUND,"appointment not found")
        );
        if (medicalRecordRepo.existsByAppointmentId(request.appointmentId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Medical record already exists for this appointment"
            );
        }
        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setAppointment(appointment);
        medicalRecord.setChiefComplaint(request.chiefComplaint());
        medicalRecord.setSymptoms(request.symptoms());
        medicalRecord.setClinicalObservation(request.clinicalObservation());
        medicalRecord.setDiagnosis(request.diagnosis());
        medicalRecord.setClinicalNotes(request.clinicalNotes());
        medicalRecord.setTreatmentPlan(request.treatmentPlan());

        return medicalRecordRepo.save(medicalRecord);
    }

    @Override
    @Transactional
    public MedicalRecord updateMedicalRecord(UUID medicalRecordId, UpdateMedicalRecord request) {
        MedicalRecord medicalRecord = getMedicalRecordById(medicalRecordId);
        medicalRecord.setChiefComplaint(request.chiefComplaint());
        medicalRecord.setSymptoms(request.symptoms());
        medicalRecord.setClinicalObservation(request.clinicalObservation());
        medicalRecord.setDiagnosis(request.diagnosis());
        medicalRecord.setClinicalNotes(request.clinicalNotes());
        medicalRecord.setTreatmentPlan(request.treatmentPlan());
        return medicalRecordRepo.save(medicalRecord);
    }

    @Override
    @Transactional
    public void deleteMedicalRecord(UUID medicalRecordId) {
       MedicalRecord medicalRecord = getMedicalRecordById(medicalRecordId);
       medicalRecordRepo.delete(medicalRecord);
    }
}
