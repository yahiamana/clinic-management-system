package com.clinic.clinic.ClinicManagementSystem.controllers.departments;

import com.clinic.clinic.ClinicManagementSystem.abstracts.DepartmentService;
import com.clinic.clinic.ClinicManagementSystem.models.Department;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/patient/departments")
public class DepartmentPatientController {
    private final DepartmentService departmentService;
    public DepartmentPatientController(DepartmentService departmentService){
        this.departmentService=departmentService;
    }
    @GetMapping
    ResponseEntity<List<Department>> getAllDepartment(){
        List<Department> departments = departmentService.getAllDepartment();
        return new ResponseEntity<>(departments, HttpStatus.OK);
    }

    @GetMapping("/{departmentId}")
    ResponseEntity<Department> getDepartmentById(@PathVariable UUID departmentId){
        Department department =  departmentService.getDepartmentById(departmentId);
        return new ResponseEntity<>(department,HttpStatus.OK);
    }
}
