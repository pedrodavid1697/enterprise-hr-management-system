package com.example.hr_management_system.service;


import com.example.hr_management_system.dto.EmployeeRequest;
import com.example.hr_management_system.dto.EmployeeResponse;
import com.example.hr_management_system.entity.Department;
import com.example.hr_management_system.entity.Employee;
import com.example.hr_management_system.exception.DepartmentNotFoundException;
import com.example.hr_management_system.exception.DuplicateEmailException;
import com.example.hr_management_system.exception.EmployeeNotFoundException;
import com.example.hr_management_system.repository.DepartmentRepository;
import com.example.hr_management_system.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private Department department;

    @BeforeEach
    void setUp() {
        department = new Department();
        department.setDepartmentId(10L);
        department.setDepartmentName("Engineering");
        department.setLocation("Kolkata");
    }

    @Test
    void createEmployeeSuccessfully() {

        EmployeeRequest request = new EmployeeRequest(
                "David",
                "david@example.com",
                new BigDecimal("50000"),
                LocalDate.now(),
                "Active",
                10L );

        when(employeeRepository.existsByEmailIgnoreCase("david@example.com")).thenReturn(false);

        when(departmentRepository.findById(10L)).thenReturn(Optional.of(department));

        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> {

                    Employee employee = invocation.getArgument(0);

                    employee.setEmployeeId(10L);
                    employee.setJoiningDate(LocalDate.now());

                    return employee;
                });

        EmployeeResponse response = employeeService.createEmployee(request);

        assertNotNull(response);

        assertEquals(10L, response.employeeId());
        assertEquals("David", response.employeeName());
        assertEquals("david@example.com", response.email());
        assertEquals(10L, response.departmentId());
        assertEquals("Engineering", response.departmentName());
        verify(employeeRepository).save(any(Employee.class));


    }

    @Test
    void createEmployeeWithDuplicateEmail() {

        EmployeeRequest request = new EmployeeRequest(
                "David",
                "david@example.com",
                new BigDecimal("50000"),
                LocalDate.now(),
                "Active",
                10L );

        when(employeeRepository.existsByEmailIgnoreCase("david@example.com"))
                .thenReturn(true);

        assertThrows(
                DuplicateEmailException.class,() -> employeeService.createEmployee(request)
        );

        verify(employeeRepository, never()).save(any(Employee.class));

    }

    @Test
    void getEmployeeWhenEmployeeDoesNotExist() {

        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class, () ->
                        employeeService.getEmployeeById(999L)
        );

    }

    @Test
    void createEmployeeWhenDepartmentDoesNotExist() {

        EmployeeRequest request = new EmployeeRequest(
                "David",
                "david@example.com",
                new BigDecimal("50000"),
                LocalDate.now(),
                "Active",
                99L );

        when(employeeRepository.existsByEmailIgnoreCase("david@example.com")).thenReturn(false);

        when(departmentRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                DepartmentNotFoundException.class, () ->
                        employeeService.createEmployee(request)
        );

        verify(employeeRepository, never()).save(any(Employee.class));

    }

//    @Test
//    void assignEmployeeToDepartmentSuccessfully() {
//        EmployeeRequest request = new EmployeeRequest(
//                "David",
//                "david@example.com",
//                new BigDecimal("55000"),
//                "Active",
//                10L );
//
//        when(employeeRepository.existsByEmailIgnoreCase("david@example.com"))
//                .thenReturn(false);
//
//        when(departmentRepository.findById(10L))
//                .thenReturn(Optional.of(department));
//
//        when(employeeRepository.save(any(Employee.class)))
//                .thenAnswer(invocation -> {
//                    Employee employee = invocation.getArgument(0);
//                    employee.setEmployeeId(15L);
//                    employee.setJoiningDate(LocalDate.now());
//                    return employee;
//                });
//
//        EmployeeResponse response = employeeService.createEmployee(request);
//
//        assertEquals(10L, response.departmentId());
//        assertEquals("Engineering", response.departmentName());
//
//        verify(departmentRepository).findById(10L);
//    }


    @Test
    void assignEmployeeToDepartmentSuccessfully() {

        Long employeeId = 15L;
        Long departmentId = 10L;

        Employee employee = new Employee();

        employee.setEmployeeId(employeeId);
        employee.setEmployeeName("David");
        employee.setEmail("david@example.com");
        employee.setSalary(new BigDecimal("55000"));
        employee.setJoiningDate(LocalDate.now());
        employee.setEmploymentStatus("Active");
        employee.setJoiningDate(LocalDate.now());

        // Mock employee retrieval
        when(employeeRepository.findById(employeeId))
                .thenReturn(Optional.of(employee));

        // Mock department retrieval
        when(departmentRepository.findById(departmentId))
                .thenReturn(Optional.of(department));

        // Mock employee save
        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Execute service method
        EmployeeResponse response =
                employeeService.assignDepartment(employeeId, departmentId);

        // Assertions
        assertNotNull(response);

        assertEquals(employeeId, response.employeeId());
        assertEquals(departmentId, response.departmentId());
        assertEquals("Engineering", response.departmentName());

        // Verify repository calls
        verify(employeeRepository).findById(employeeId);

        verify(departmentRepository).findById(departmentId);

        verify(employeeRepository).save(any(Employee.class));
    }

//    @Test
//    void createEmployeeWithNonExistentDepartment() {
//        EmployeeRequest request = new EmployeeRequest(
//                "David",
//                "david@example.com",
//                new BigDecimal("60000"),
//                "Active",
//                99L );
//
//        when(employeeRepository.existsByEmailIgnoreCase("david@example.com"))
//                .thenReturn(false);
//
//        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());
//
//        assertThrows(
//                DepartmentNotFoundException.class, () ->
//                        employeeService.createEmployee(request) );
//
//        verify(employeeRepository, never()).save(any(Employee.class));
//    }

    @Test
    void updateEmployeeWithDuplicateEmail() {
        Long employeeId = 10L;
        Employee employee = new Employee();
        employee.setEmployeeId(employeeId);
        employee.setEmployeeName("David");
        employee.setEmail("david@example.com");
        employee.setSalary(new BigDecimal("42000"));
        employee.setJoiningDate(LocalDate.now());
        employee.setEmploymentStatus("Active");
        employee.setDepartment(department);

        EmployeeRequest request = new EmployeeRequest(
                "David",
                "david@example.com",
                new BigDecimal("42000"),
                LocalDate.now(),
                "Active",
                10L );

        when(employeeRepository.findById(10L)).thenReturn(Optional.of(employee));

        when(employeeRepository.existsByEmailIgnoreCaseAndEmployeeIdNot("david@example.com", employeeId))
                .thenReturn(true);

        assertThrows(
                DuplicateEmailException.class, ()->
                        employeeService.updateEmployee(employeeId, request)
        );

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void deleteNonExistentEmployee() {
        Long employeeId = 99L;

        when(employeeRepository.existsById(employeeId)).thenReturn(false);

        assertThrows(
                EmployeeNotFoundException.class, () ->
                        employeeService.deleteEmployee(employeeId) );
        verify(employeeRepository).existsById(employeeId);

        verify(employeeRepository, never()).deleteById(anyLong());

    }


    @Test
    void updateEmploymentStatusSuccessfully() {
        Long employeeId = 10L;
        Employee employee = new Employee();
        employee.setEmployeeId(employeeId);
        employee.setEmployeeName("David");
        employee.setEmail("david@example.com");
        employee.setSalary(new BigDecimal("58000"));
        employee.setJoiningDate(LocalDate.now());
        employee.setEmploymentStatus("Active");
        employee.setDepartment(department);

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));

        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation-> invocation.getArgument(0));

        EmployeeResponse response = employeeService.updateEmploymentStatus(
                employeeId, "Inactive");

        assertNotNull(response);

        assertEquals("Inactive", response.employmentStatus());

        verify(employeeRepository).save(any(Employee.class));
    }


    //Pagination
    @Test
    void searchEmployeeSuccessfully() {
        Employee employee1 = new Employee();
        employee1.setEmployeeId(10L);
        employee1.setEmployeeName("David");
        employee1.setEmail("david@example.com");
        employee1.setSalary(new BigDecimal("50000"));
        employee1.setJoiningDate(LocalDate.now());
        employee1.setEmploymentStatus("Active");
        employee1.setDepartment(department);
        employee1.setJoiningDate(LocalDate.now());

        Employee employee2 = new Employee();
        employee2.setEmployeeId(11L);
        employee2.setEmployeeName("Bravo");
        employee2.setEmail("bravo@example.com");
        employee2.setSalary(new BigDecimal("56000"));
        employee2.setJoiningDate(LocalDate.now());
        employee2.setEmploymentStatus("Active");
        employee2.setDepartment(department);
        employee2.setJoiningDate(LocalDate.now());

        List<Employee> employees = List.of(employee1, employee2);

        Pageable pageable = PageRequest.of(0, 5);
        Page<Employee> employeePage = new PageImpl<>(employees, pageable, employees.size());

        when(employeeRepository.findByEmployeeNameContainingIgnoreCase(
                "David", pageable)).thenReturn(employeePage);

        Page<EmployeeResponse> response = employeeService.searchEmployees("David", pageable);

        assertNotNull(response);

        assertEquals(2, response.getTotalElements());
        assertEquals(0, response.getNumber());
        assertEquals(5, response.getSize());

        assertEquals("David", response.getContent().get(0).employeeName());

        assertEquals("Bravo", response.getContent().get(1).employeeName());

        verify(employeeRepository).findByEmployeeNameContainingIgnoreCase("David",
                pageable);

    }

    //Zero Employee Id
    @Test
    void getEmployeeByIdWithZero() {
        assertThrows(
                IllegalArgumentException.class, () ->
                        employeeService.getEmployeeById(0L)  );
        verify(employeeRepository, never()).findById(anyLong());
    }


    //Negative Employee Id
    @Test
    void getEmployeeByIdWithNegativeId() {

        assertThrows(
                IllegalArgumentException.class, ()->
                        employeeService.getEmployeeById(-10L) );
        verify(employeeRepository, never()).findById(anyLong());
    }


    //Null Employee Id
    @Test
    void getEmployeeByIdWithNull() {

        assertThrows(
                IllegalArgumentException.class, ()->
                        employeeService.getEmployeeById(null) );
        verify(employeeRepository, never()).findById(anyLong());
    }


    //Zero Department Id
    @Test
    void getEmployeeWithZeroDepartmentId() {

        EmployeeRequest request = new EmployeeRequest(
                "David",
                "david@example.com",
                new BigDecimal ("40000"),
                LocalDate.now(),
                "Active",
                0L );

        assertThrows(
                IllegalArgumentException.class, () ->
                        employeeService.createEmployee(request) );

        verify(departmentRepository, never()).findById(anyLong());

        verify(employeeRepository, never()).save(any(Employee.class));
    }


    //Negative Department Id
    @Test
    void createEmployeeWithNegativeDepartmentId() {

        EmployeeRequest request = new EmployeeRequest(
                "David",
                "david@example.com",
                new BigDecimal("52000"),
                LocalDate.now(),
                "Active",
                -10L );

        assertThrows(
                IllegalArgumentException.class, ()->
                        employeeService.createEmployee(request) );

        verify(departmentRepository, never()).findById(anyLong());

        verify(employeeRepository, never()).save(any(Employee.class));
    }


//    //Helper method
//    private void validateEmployeeId(Long employeeId) {
//        if(employeeId == null || employeeId <=0) {
//            throw new IllegalArgumentException("Employee Id should be greater than zero");
//        }
//    }

}
