package com.ankit.employee_service.service;

import java.util.List;

import com.ankit.employee_service.model.EmployeeCreateRequest;
import com.ankit.employee_service.model.EmployeeResponse;
import com.ankit.employee_service.model.EmployeeWithDepartment;

import jakarta.validation.Valid;

public interface EmployeeService {

    EmployeeResponse createEmployee(@Valid EmployeeCreateRequest employeeCreateRequest);

    EmployeeResponse getEmployeeById(Long longValue);

    List<EmployeeResponse> getAllEmployees();

    String deleteByEmployeeId(Long employeeId);

    List<EmployeeWithDepartment> getEmployeeWithDepartment();

}
