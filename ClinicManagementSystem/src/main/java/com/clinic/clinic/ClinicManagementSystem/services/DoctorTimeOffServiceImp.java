
package com.clinic.clinic.ClinicManagementSystem.services;

import com.clinic.clinic.ClinicManagementSystem.abstracts.DoctorTimeOffService;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.CreateDoctorTimeOff;
import com.clinic.clinic.ClinicManagementSystem.dtos.doctor.UpdateDoctorTimeOff;
import com.clinic.clinic.ClinicManagementSystem.models.Doctor;
import com.clinic.clinic.ClinicManagementSystem.models.DoctorTimeOff;
import com.clinic.clinic.ClinicManagementSystem.repositories.DoctorRepo;
import com.clinic.clinic.ClinicManagementSystem.repositories.DoctorTimeOffRepo;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DoctorTimeOffServiceImp implements DoctorTimeOffService {

    private final DoctorTimeOffRepo doctorTimeOffRepo;
    private final DoctorRepo doctorRepo;

    public DoctorTimeOffServiceImp(
            DoctorTimeOffRepo doctorTimeOffRepo,
            DoctorRepo doctorRepo
    ) {
        this.doctorTimeOffRepo = doctorTimeOffRepo;
        this.doctorRepo = doctorRepo;
    }

    private Doctor findDoctor(UUID doctorId) {
        return doctorRepo.findById(doctorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Doctor not found"
                ));
    }

    @Override
    @Transactional
    public DoctorTimeOff createTimeOff(CreateDoctorTimeOff request) {

        Doctor doctor = findDoctor(request.doctorId());

        validatePeriod(request.startTime(), request.endTime());

        boolean overlapping =
                doctorTimeOffRepo
                        .existsByDoctor_IdAndStartTimeLessThanAndEndTimeGreaterThan(
                                doctor.getId(),
                                request.endTime(),
                                request.startTime()
                        );

        if (overlapping) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Time off overlaps with an existing time off"
            );
        }

        DoctorTimeOff doctorTimeOff = new DoctorTimeOff();

        doctorTimeOff.setDoctor(doctor);
        doctorTimeOff.setStartTime(request.startTime());
        doctorTimeOff.setEndTime(request.endTime());
        doctorTimeOff.setReason(request.reason());

        return doctorTimeOffRepo.save(doctorTimeOff);
    }

    @Override
    @Transactional
    public DoctorTimeOff updateTimeOff(
            UUID timeOffId,
            UpdateDoctorTimeOff request
    ) {

        DoctorTimeOff doctorTimeOff = getTimeOffById(timeOffId);

        validatePeriod(request.startTime(), request.endTime());

        boolean overlapping =
                doctorTimeOffRepo
                        .existsByDoctor_IdAndIdNotAndStartTimeLessThanAndEndTimeGreaterThan(
                                doctorTimeOff.getDoctor().getId(),
                                timeOffId,
                                request.endTime(),
                                request.startTime()
                        );

        if (overlapping) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Time off overlaps with an existing time off"
            );
        }

        doctorTimeOff.setStartTime(request.startTime());
        doctorTimeOff.setEndTime(request.endTime());
        doctorTimeOff.setReason(request.reason());

        return doctorTimeOffRepo.save(doctorTimeOff);
    }

    @Override
    @Transactional
    public void deleteTimeOff(UUID timeOffId) {

        DoctorTimeOff doctorTimeOff = getTimeOffById(timeOffId);

        doctorTimeOffRepo.delete(doctorTimeOff);
    }

    @Override
    @Transactional(readOnly = true)
    public DoctorTimeOff getTimeOffById(UUID timeOffId) {

        return doctorTimeOffRepo.findById(timeOffId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Time off not found"
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoctorTimeOff> getAllTimeOffs() {

        return doctorTimeOffRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoctorTimeOff> getTimeOffsByDoctor(UUID doctorId) {

        findDoctor(doctorId);

        return doctorTimeOffRepo.findByDoctor_Id(doctorId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoctorTimeOff> getTimeOffsByPeriod(
            UUID doctorId,
            LocalDateTime startAt,
            LocalDateTime endAt
    ) {

        validatePeriod(startAt, endAt);

        findDoctor(doctorId);

        return doctorTimeOffRepo
                .findByDoctor_IdAndStartTimeLessThanAndEndTimeGreaterThan(
                        doctorId,
                        endAt,
                        startAt
                );
    }

    private void validatePeriod(
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {

        if (startTime == null ||
                endTime == null ||
                !startTime.isBefore(endTime)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid time-off period: start must be before end"
            );
        }
    }
}
