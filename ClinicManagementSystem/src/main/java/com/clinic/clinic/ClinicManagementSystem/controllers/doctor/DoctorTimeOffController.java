package com.clinic.clinic.ClinicManagementSystem.controllers.doctor;

import com.clinic.clinic.ClinicManagementSystem.abstracts.DoctorTimeOffService;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.CreateDoctorTimeOff;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.UpdateDoctorTimeOff;
import com.clinic.clinic.ClinicManagementSystem.models.DoctorTimeOff;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RequestMapping("/api/v1/doctor/doctortimeoffs")
@RestController
public class DoctorTimeOffController {
    private final DoctorTimeOffService doctorTimeOffService;
    public DoctorTimeOffController(DoctorTimeOffService doctorTimeOffService){
        this.doctorTimeOffService=doctorTimeOffService;
    }

    @GetMapping
    ResponseEntity<List<DoctorTimeOff>> getAllDoctorTimeOffs(){
        List<DoctorTimeOff> doctorTimeOffs = doctorTimeOffService.getAllTimeOffs();
        return new ResponseEntity<>(doctorTimeOffs, HttpStatus.OK);
    }
    @GetMapping("/{doctorId}")
    ResponseEntity<List<DoctorTimeOff>> getAllDoctorTimeOffsByDoctor(@PathVariable UUID doctorId){
        List<DoctorTimeOff> doctorTimeOffs = doctorTimeOffService.getTimeOffsByDoctor(doctorId);
        return new ResponseEntity<>(doctorTimeOffs, HttpStatus.OK);
    }
    @GetMapping("/{doctorId}/period")
    ResponseEntity<List<DoctorTimeOff>> getAllDoctorTimeOffsByPeriod(
            @PathVariable UUID doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startAt,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endAt){
        List<DoctorTimeOff> doctorTimeOffs = doctorTimeOffService.getTimeOffsByPeriod(doctorId,startAt,endAt);
        return new ResponseEntity<>(doctorTimeOffs, HttpStatus.OK);
    }
    @DeleteMapping("/{doctorTimeOffId}")
    ResponseEntity<Void> deleteDoctorTimeOff(@PathVariable UUID doctorTimeOffId ){
        doctorTimeOffService.deleteTimeOff(doctorTimeOffId);
        return new ResponseEntity<Void>(HttpStatus.NO_CONTENT);
    }
    @PostMapping
    ResponseEntity<DoctorTimeOff> createDoctorTimeOff(@RequestBody @Valid CreateDoctorTimeOff request){
        DoctorTimeOff doctorTimeOff = doctorTimeOffService.createTimeOff(request);
        return new ResponseEntity<>(doctorTimeOff,HttpStatus.CREATED);
    }
    @PutMapping("/{doctorTimeOffId}")
    ResponseEntity<DoctorTimeOff> updateDoctorTimeOff(@PathVariable UUID doctorTimeOffId ,@RequestBody @Valid UpdateDoctorTimeOff request){
        DoctorTimeOff doctorTimeOff = doctorTimeOffService.updateTimeOff(doctorTimeOffId,request);
        return new ResponseEntity<>(doctorTimeOff,HttpStatus.OK);
    }
}
