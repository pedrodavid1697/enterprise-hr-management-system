package com.example.hr_management_system.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateEmployeeStatusRequest(
        @NotNull(message ="Employment status is required")
        String status
) {
}
