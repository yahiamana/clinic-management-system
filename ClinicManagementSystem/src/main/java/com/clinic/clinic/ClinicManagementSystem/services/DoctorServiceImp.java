package com.clinic.clinic.ClinicManagementSystem.services;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.DoctorResponse;
import org.springframework.transaction.annotation.Transactional;

import com.clinic.clinic.ClinicManagementSystem.abstracts.DoctorService;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.CreateDoctor;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.UpdateDoctor;
import com.clinic.clinic.ClinicManagementSystem.models.Department;
import com.clinic.clinic.ClinicManagementSystem.models.Doctor;
import com.clinic.clinic.ClinicManagementSystem.models.User;
import com.clinic.clinic.ClinicManagementSystem.models.enums.Role;
import com.clinic.clinic.ClinicManagementSystem.repositories.DepartmentRepo;
import com.clinic.clinic.ClinicManagementSystem.repositories.DoctorRepo;
import com.clinic.clinic.ClinicManagementSystem.repositories.UserRepo;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class DoctorServiceImp implements DoctorService {
    private final DoctorRepo doctorRepo;
    private final UserRepo userRepo;
    private final DepartmentRepo departmentRepo;
    public  DoctorServiceImp(DoctorRepo doctorRepo,UserRepo userRepo,DepartmentRepo departmentRepo){
        this.doctorRepo=doctorRepo;
        this.userRepo=userRepo;
        this.departmentRepo=departmentRepo;
    }
    @Override
    @Transactional(readOnly = true)
    public List<DoctorResponse> getAllDoctors() {
        return doctorRepo.findAll().stream().map(DoctorResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DoctorResponse getDoctorById(UUID doctorId) {
        return DoctorResponse.from(findDoctor(doctorId));
    }
    private Doctor findDoctor(UUID doctorId) {
        return doctorRepo.findById(doctorId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
    }

    @Override
    @Transactional
    public DoctorResponse createDoctor(CreateDoctor doctor) {
        User user = userRepo.findById(doctor.userId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));

        Department department = departmentRepo.findById(doctor.departmentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Department not found"
                ));

        if (doctorRepo.existsByUserId(doctor.userId())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "doctor already exist");
        }
        if (doctorRepo.existsByLicenseNumber(doctor.licenseNumber())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "license already exist");
        }
       Doctor createdDoctor = new Doctor();
        createdDoctor.setUser(user);
        createdDoctor.setDepartment(department);
        createdDoctor.setLicenseNumber(doctor.licenseNumber());
        createdDoctor.setExperienceYear(doctor.experienceYear());
        createdDoctor.setBio(doctor.bio());
        user.setRole(Role.DOCTOR);
        return DoctorResponse.from(doctorRepo.save(createdDoctor));
    }

    @Override
    public void deleteDoctor(UUID doctorId) {
        Doctor doctor = findDoctor(doctorId);
        doctor.getUser().setRole(Role.PATIENT);
        doctorRepo.delete(doctor);

    }

    @Override
    @Transactional
    public DoctorResponse updateDoctor(UUID doctorId, UpdateDoctor doctor) {
        Doctor updatedDoctor = findDoctor(doctorId);

        Department department = departmentRepo.findById(doctor.departmentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Department not found"
                ));

        if (doctorRepo.existsByLicenseNumberAndIdNot(
                doctor.licenseNumber(), doctorId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "License already exists"
            );
        }

        updatedDoctor.setDepartment(department);
        updatedDoctor.setLicenseNumber(doctor.licenseNumber());
        updatedDoctor.setExperienceYear(doctor.experienceYear());
        updatedDoctor.setBio(doctor.bio());

        return DoctorResponse.from(doctorRepo.save(updatedDoctor));
    }
}
