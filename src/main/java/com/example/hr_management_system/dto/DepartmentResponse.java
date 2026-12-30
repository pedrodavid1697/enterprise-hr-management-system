package com.example.hr_management_system.dto;

import java.time.LocalDateTime;

public record DepartmentResponse (
        Long departmentId,
        String departmentName,
        String location,
        LocalDateTime createdAt

){
}
