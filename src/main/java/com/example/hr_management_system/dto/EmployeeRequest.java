package com.example.hr_management_system.dto;

import com.example.hr_management_system.entity.Department;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeRequest (

        @NotBlank(message = "Employee name is required")
        @Size(max = 50, message = "character should not exceed 50")
        String name,
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,
        @NotNull(message = "Salary cannot be empty")
        @Positive(message = "Salary must be greater than zero")
        BigDecimal salary,
        @NotNull(message = "Joining date can't be blank")
        LocalDate joiningDate,
        @NotBlank(message = "Employment Status cannot be empty")
        String employmentStatus,
        @NotNull(message = "Department is required")
        @Positive
        Long departmentId
) {
}
