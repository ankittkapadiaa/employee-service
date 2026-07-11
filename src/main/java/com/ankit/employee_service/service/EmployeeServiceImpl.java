package com.ankit.employee_service.service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.ankit.employee_service.entity.Employee;
import com.ankit.employee_service.model.EmployeeCreateRequest;
import com.ankit.employee_service.model.EmployeeResponse;
import com.ankit.employee_service.repository.EmployeeRepository;

import jakarta.validation.Valid;

@Service
@Validated
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    private final ModelMapper modelMapper;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, ModelMapper modelMapper) {
        this.employeeRepository = employeeRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public EmployeeResponse createEmployee(@Valid EmployeeCreateRequest employeeCreateRequest) {
        Employee empReq = modelMapper.map(employeeCreateRequest, Employee.class);
        var savedEmployee = employeeRepository.save(empReq);
        return modelMapper.map(savedEmployee, EmployeeResponse.class);
    }

    @Override
    public EmployeeResponse getEmployeeById(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .map(e -> modelMapper.map(e, EmployeeResponse.class))
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + employeeId));

    }

    @Override
    public List<EmployeeResponse> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(e -> modelMapper.map(e, EmployeeResponse.class))
                .toList();
    }

    @Override
    public String deleteByEmployeeId(Long employeeId) {
        employeeRepository.deleteById(employeeId);
        return "Employee with id: " + employeeId + " deleted successfully.";
    }

}
