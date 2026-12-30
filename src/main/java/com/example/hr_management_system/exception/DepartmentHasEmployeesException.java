package com.example.hr_management_system.exception;

public class DepartmentHasEmployeesException extends RuntimeException {
    public DepartmentHasEmployeesException(String message) {
        super(message);
    }
}
