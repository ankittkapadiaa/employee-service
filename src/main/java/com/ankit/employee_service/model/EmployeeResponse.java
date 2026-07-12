package com.ankit.employee_service.model;

import java.time.LocalDate;

import com.ankit.employee_service.entity.Gender;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.PastOrPresent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * EmployeeResponse
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EmployeeResponse {

    private Long id;

    @Past(message = "Birth date must be in the past or present")
    @NotEmpty(message = "Birth date cannot be empty")
    private LocalDate birthDate;

    @PastOrPresent(message = "Hire date must be in the past or present")
    @NotEmpty(message = "Hire date cannot be empty")
    private LocalDate hireDate;

    @NotEmpty(message = "First name cannot be empty")
    private String firstName;

    @NotEmpty(message = "Last name cannot be empty")
    private String lastName;

    @NotEmpty(message = "Gender cannot be empty")
    private Gender gender;

    @NotNull
    private Long departmentId;
}
