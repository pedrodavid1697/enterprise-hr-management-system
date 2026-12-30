package com.example.hr_management_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DepartmentRequest (
        @NotBlank(message = "Department Name is required")
        @Size(max = 50, message = "Character should not exceed 50")
        String departmentName,

        @NotBlank(message = "Location is required")
        String location
){
}
