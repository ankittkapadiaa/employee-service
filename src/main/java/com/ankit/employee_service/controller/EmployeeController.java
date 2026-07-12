package com.ankit.employee_service.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ankit.employee_service.model.EmployeeCreateRequest;
import com.ankit.employee_service.model.EmployeeResponse;
import com.ankit.employee_service.model.EmployeeWithDepartment;
import com.ankit.employee_service.service.EmployeeService;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    public EmployeeResponse createEmployee(@RequestBody @Valid EmployeeCreateRequest employeeCreateRequest) {
        // Implement the logic to create an employee using the employeeService
        System.out.println("Reached createEmployee endpoint with request: " + employeeCreateRequest);
        return employeeService.createEmployee(employeeCreateRequest); // Replace with actual implementation
    }

    @GetMapping
    public List<EmployeeResponse> getAllEmployees() {
        // Implement the logic to retrieve all employees using the employeeService
        return employeeService.getAllEmployees(); // Replace with actual implementation
    }

    @GetMapping("{employeeId}")
    public EmployeeResponse getEmployeeById(@PathVariable(value = "employeeId") Long employeeId) {
        return employeeService.getEmployeeById(employeeId);
    }

    @DeleteMapping("{employeeId}")
    public String deleteByEmployeeId(@PathVariable(value = "employeeId") Long employeeId) {
        return employeeService.deleteByEmployeeId(employeeId);
    }

    @GetMapping("with-department")
    public List<EmployeeWithDepartment> getEmployeeWithDepartments() {
        return employeeService.getEmployeeWithDepartment();
    }

}
