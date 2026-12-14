package com.clinic.clinic.ClinicManagementSystem.repositories;

import com.clinic.clinic.ClinicManagementSystem.models.PrescriptionItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;
@Repository
public interface PrescriptionItemRepo extends JpaRepository<PrescriptionItem, UUID> {
    void deleteByPrescriptionId(UUID prescriptionId);
    List<PrescriptionItem> findByPrescriptionId(UUID prescriptionId);
}
