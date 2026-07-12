package com.ankit.employee_service.model;

import java.time.LocalDate;

import com.ankit.employee_service.entity.Gender;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class EmployeeWithDepartment {
    private Long id;

    private LocalDate birthDate;

    private LocalDate hireDate;

    private String firstName;

    private String lastName;

    private Gender gender;

    private Long departmentId;

    private DepartmentCreateResponse departmentCreateResponse;

}
