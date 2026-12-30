package com.example.hr_management_system.dto;


import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse (
        Long employeeId,
        String employeeName,
        String email,
        BigDecimal salary,
        LocalDate joiningDate,
        String employmentStatus,
        Long departmentId,
        String departmentName
){
}
