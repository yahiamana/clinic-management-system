package com.clinic.clinic.ClinicManagementSystem.services;

import com.clinic.clinic.ClinicManagementSystem.abstracts.DepartmentService;
import com.clinic.clinic.ClinicManagementSystem.dtos.deparments.CreateDepartment;
import com.clinic.clinic.ClinicManagementSystem.dtos.deparments.UpdateDepartment;
import com.clinic.clinic.ClinicManagementSystem.models.Department;
import com.clinic.clinic.ClinicManagementSystem.repositories.DepartmentRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class DepartmentServiceImp implements DepartmentService {
    private final DepartmentRepo departmentRepo;
    public DepartmentServiceImp(DepartmentRepo departmentRepo){
        this.departmentRepo=departmentRepo;
    }
    @Override
    public Department createDepartment(CreateDepartment request) {
        if (departmentRepo.existsByName(request.name())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "name already in use");
        }
        Department department = new Department();
        department.setName(request.name());
        department.setSlug(request.slug());
        department.setDescription(request.description());
        department.setActive(true);
        return departmentRepo.save(department);
    }

    @Override
    public Department updateDepartment(UUID departmentId, UpdateDepartment request) {
        Department department = getDepartmentById(departmentId);
        if (departmentRepo.existsByNameAndIdNot(
                request.name(), departmentId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Department name already in use"
            );
        }
        department.setName(request.name());
        department.setSlug(request.slug());
        department.setDescription(request.description());


        return departmentRepo.save(department);
    }

    @Override
    public Department getDepartmentById(UUID departmentId) {
         return departmentRepo.findById(departmentId).orElseThrow(
                 () -> new ResponseStatusException(
                         HttpStatus.NOT_FOUND,
                         "not found"
                 )
         );
    }

    @Override
    public List<Department> getAllDepartment() {
        return departmentRepo.findAll();
    }

    @Override
    public Department deleteDepartment(UUID departmentId) {
       Department department = getDepartmentById(departmentId);
       departmentRepo.delete(department);

        return department;
    }
}
