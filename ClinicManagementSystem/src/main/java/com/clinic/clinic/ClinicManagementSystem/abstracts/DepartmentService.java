package com.clinic.clinic.ClinicManagementSystem.abstracts;

import com.clinic.clinic.ClinicManagementSystem.dtos.deparments.CreateDepartment;
import com.clinic.clinic.ClinicManagementSystem.dtos.deparments.UpdateDepartment;
import com.clinic.clinic.ClinicManagementSystem.models.Department;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DepartmentService {
    Department createDepartment(CreateDepartment department);
    Department updateDepartment(UUID departmentId, UpdateDepartment department);
    Department getDepartmentById(UUID departmentId);
    List<Department> getAllDepartment();
    Department deleteDepartment(UUID departmentId);
}
