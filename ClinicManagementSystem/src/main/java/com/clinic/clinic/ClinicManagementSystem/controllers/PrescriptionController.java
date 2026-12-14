package com.clinic.clinic.ClinicManagementSystem.controllers;

import com.clinic.clinic.ClinicManagementSystem.abstracts.PrescriptionService;
import com.clinic.clinic.ClinicManagementSystem.dtos.prescription.CreatePrescription;
import com.clinic.clinic.ClinicManagementSystem.dtos.prescription.UpdatePrescription;
import com.clinic.clinic.ClinicManagementSystem.models.Prescription;
import com.clinic.clinic.ClinicManagementSystem.repositories.PrescriptionRepo;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/doctor/prescription")
public class PrescriptionController {
    private final PrescriptionService prescriptionService;
    public PrescriptionController(PrescriptionService prescriptionService){
        this.prescriptionService=prescriptionService;
    }
    @GetMapping
    ResponseEntity<List<Prescription>> getAllPrescriptions(){
        List<Prescription> prescriptions = prescriptionService.getAllPrescriptions();
        return new ResponseEntity<>(prescriptions, HttpStatus.OK);
    }
    @GetMapping("/{prescriptionId}")
    ResponseEntity<Prescription> getPrescriptionById(@PathVariable UUID prescriptionId){
        Prescription prescription = prescriptionService.getPrescriptionById(prescriptionId);
        return new ResponseEntity<>(prescription,HttpStatus.OK);
    }
    @PostMapping
    ResponseEntity<Prescription> createPrescription(@RequestBody @Valid CreatePrescription request){
        Prescription prescription = prescriptionService.createPrescription(request);
        return new ResponseEntity<>(prescription,HttpStatus.CREATED);
    }
    @PutMapping("/{prescriptionId}")
    ResponseEntity<Prescription> updatePrescription(@PathVariable UUID prescriptionId, @RequestBody @Valid UpdatePrescription request){
        Prescription prescription = prescriptionService.updatePrescription(prescriptionId,request);
        return new ResponseEntity<>(prescription,HttpStatus.OK);
    }
    @DeleteMapping("/{prescriptionId}")
    ResponseEntity<Void> deletePrescription(@PathVariable UUID prescriptionId){
        prescriptionService.deletePrescription(prescriptionId);
        return new ResponseEntity<Void>(HttpStatus.NO_CONTENT);
    }
}
