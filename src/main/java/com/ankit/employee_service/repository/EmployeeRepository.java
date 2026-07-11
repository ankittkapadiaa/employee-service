package com.ankit.employee_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ankit.employee_service.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

}
