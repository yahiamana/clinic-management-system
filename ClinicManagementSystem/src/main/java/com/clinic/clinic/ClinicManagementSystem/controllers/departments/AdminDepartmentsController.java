package com.clinic.clinic.ClinicManagementSystem.controllers.departments;

import com.clinic.clinic.ClinicManagementSystem.abstracts.DepartmentService;
import com.clinic.clinic.ClinicManagementSystem.dtos.deparments.CreateDepartment;
import com.clinic.clinic.ClinicManagementSystem.dtos.deparments.UpdateDepartment;
import com.clinic.clinic.ClinicManagementSystem.models.Department;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/departments")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDepartmentsController {
    private final DepartmentService departmentService;
    public AdminDepartmentsController(DepartmentService departmentService){
        this.departmentService=departmentService;
    }

    @PostMapping
    ResponseEntity<Department> createDepartment(@RequestBody @Valid CreateDepartment department){
        Department createdDepartment = departmentService.createDepartment(department);
        return new ResponseEntity<>(createdDepartment, HttpStatus.CREATED);
    }

    @GetMapping
    ResponseEntity<List<Department>> getAllDepartment(){
       List<Department> departments = departmentService.getAllDepartment();
       return new ResponseEntity<>(departments,HttpStatus.OK);
    }

    @GetMapping("/{departmentId}")
    ResponseEntity<Department> getDepartmentById(@PathVariable UUID departmentId){
      Department department =  departmentService.getDepartmentById(departmentId);
      return new ResponseEntity<>(department,HttpStatus.OK);
    }

    @PutMapping("/{departmentId}")
    ResponseEntity<Department> updateDepartment(@PathVariable UUID departmentId, @RequestBody @Valid UpdateDepartment department){
        Department updatedDepartment = departmentService.updateDepartment(departmentId,department);
        return new ResponseEntity<>(updatedDepartment,HttpStatus.OK);
    }

    @DeleteMapping("/{departmentId}")
    ResponseEntity<Void> deleteDepartment(@PathVariable UUID departmentId){
        Department deletedDepartment = departmentService.deleteDepartment(departmentId);
         return new ResponseEntity<Void>(HttpStatus.NO_CONTENT);
    }

}
