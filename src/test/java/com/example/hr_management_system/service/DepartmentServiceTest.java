package com.example.hr_management_system.service;

import com.example.hr_management_system.dto.DepartmentRequest;
import com.example.hr_management_system.dto.DepartmentResponse;
import com.example.hr_management_system.entity.Department;
import com.example.hr_management_system.exception.DepartmentHasEmployeesException;
import com.example.hr_management_system.exception.DepartmentNotFoundException;
import com.example.hr_management_system.exception.DuplicateDepartmentException;
import com.example.hr_management_system.repository.DepartmentRepository;
import com.example.hr_management_system.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private DepartmentService departmentService;

    @Test
    void createDepartmentSuccessfully() {

        DepartmentRequest request = new DepartmentRequest (
                "Engineering",
                "Kolkata" );

        when(departmentRepository.existsByDepartmentNameIgnoreCase("Engineering")).thenReturn(false);

        when(departmentRepository.save(any(Department.class))).thenAnswer(invocation -> {
            Department department = invocation.getArgument(0);
            department.setDepartmentId(10L);
            return department;
        });

        DepartmentResponse response = departmentService.createDepartment(request);

        assertNotNull(response);

        assertEquals(10L, response.departmentId());

        assertEquals("Engineering", response.departmentName());

        assertEquals("Kolkata", response.location());

        verify(departmentRepository).save(any(Department.class));

    }


    @Test
    void createDuplicateDepartment() {
        DepartmentRequest request = new DepartmentRequest (
                "Engineering",
                "Kolkata" );

        when(departmentRepository.existsByDepartmentNameIgnoreCase(
                "Engineering")).thenReturn(true);

        assertThrows(
                DuplicateDepartmentException.class, () ->
                        departmentService.createDepartment(request) );

        verify(departmentRepository, never()).save(any(Department.class));

    }


    @Test
    void updateDepartmentSuccessfully() {
        Department department = new Department();

        department.setDepartmentId(10L);
        department.setDepartmentName("Development");
        department.setLocation("Kolkata");

        DepartmentRequest request = new DepartmentRequest (
                "Engineering",
                "Kolkata" );

        when(departmentRepository.findById(10L)).thenReturn(Optional.of(department));

        when(departmentRepository.existsByDepartmentNameIgnoreCaseAndDepartmentIdNot(
                "Engineering", 10L ))
                .thenReturn(false);

        when(departmentRepository.save(any(Department.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        DepartmentResponse response = departmentService.updateDepartment(10L, request);

        assertEquals("Engineering", response.departmentName());

        assertEquals("Kolkata", response.location());

    }

    @Test
    void getDepartmentWhenNotFound() {

        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                DepartmentNotFoundException.class, () -> departmentService.getDepartmentById(99L)
        );

    }

    @Test
    void preventDepartmentDeletionWhenEmployeesExist() {

        Department department = new Department();

        department.setDepartmentId(10L);

        when(departmentRepository.findById(10L)).thenReturn(Optional.of(department));

        when(employeeRepository.existsByDepartment_DepartmentId(10L)).thenReturn(true);

        assertThrows(
                DepartmentHasEmployeesException.class, () -> departmentService
                        .deleteDepartment(10L));

        verify(departmentRepository, never()).delete(any());
    }


    //Helper Method
    private void validateDepartmentId(Long departmentId) {
        if (departmentId == null || departmentId <=0) {
            throw new IllegalArgumentException("Department should be greater than zero");
        }
    }
}
