package com.example.hr_management_system.repository;


import com.example.hr_management_system.entity.Department;
import com.example.hr_management_system.entity.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@Testcontainers

public class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    private Department savedDepartment;
    private Employee savedEmployee;

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:18")
                    .withDatabaseName("hr_test_db")
                    .withUsername("test_user")
                    .withPassword("test_password");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @BeforeEach
    void setUp() {
        // STEP 1: Create Department

        Department department = new Department();

        department.setDepartmentName("Engineering");
        department.setLocation("Kolkata");

        // STEP 2: Save Department

        savedDepartment = departmentRepository.save(department);

        // STEP 3: Create Employee

        Employee employee = new Employee();

        employee.setEmployeeName("David Pedro");
        employee.setEmail("david@company.com");
        employee.setSalary(new BigDecimal("50000.00"));
        employee.setEmploymentStatus("ACTIVE");

        // STEP 4: Assign Department to Employee

        employee.setDepartment(savedDepartment);

        // STEP 5: Save Employee

        savedEmployee = employeeRepository.save(employee);

    }

    //Test : 1 Check email exists(case Insensitive)
    @Test
    void existsByEmailIgnoreCase_shouldReturnTrue() {
        //Arrange
        //Save an employee with email david@example.com

        //act
        boolean exists = employeeRepository.existsByEmailIgnoreCase("DAVID@COMPANY.COM");

        //Assert
        assertThat(exists).isTrue();
    }

    //Test 2: Check Employee assigned to department
    @Test
    void existsByDepartmentId_shouldReturnTrue() {
        //Arrange
        //Create Department
        //Create Employee assigned to department

        //Act
        Long departmentId = savedDepartment.getDepartmentId();

        boolean exists = employeeRepository.existsByDepartment_DepartmentId(departmentId);

        //assert
        assertThat(exists).isTrue();
    }

    //Test 3: Search Employee by Partial name
    @Test
    void findByEmployeeNameContainingIgnoreCase_shouldReturnEmployees() {
        //Arrange
        //Save Employee name David Pedro
        //Act
        Page<Employee> result = employeeRepository.findByEmployeeNameContainingIgnoreCase(
                "david", PageRequest.of(0,10) );

        //Assert
        assertThat(result.getContent()).hasSize(1);

        assertThat(result.getContent().get(0).getEmployeeName()).isEqualTo("David Pedro");
    }

    //Test 4: Find Employees by department with Pagination


}
