package com.example.hr_management_system.repository;


import com.example.hr_management_system.entity.Department;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@Testcontainers

public class DepartmentRepositoryTest {

    @Autowired
    private DepartmentRepository departmentRepository;

    private Department savedDepartment;

    @BeforeEach
    void setUp() {

        // Step 1: Create Department
        Department department = new Department();

        department.setDepartmentName("Engineering");
        department.setLocation("Kolkata");

        // Step 2: Save Department
        savedDepartment = departmentRepository.save(department);
    }

    //Test:1 Check department Name(case insensitive)
    @Test
    void existsByDepartmentNameIgnoreCase_shouldReturnTrue() {
        //Arrange
//        Department department = createDepartment(
//                "Engineering",
//                "Kolkata"
//        );
//        departmentRepository.save(department);

        //Act
        boolean exists = departmentRepository.existsByDepartmentNameIgnoreCase("Engineering");

        //Assert
        assertThat(exists).isTrue();

    }

    //Test 2: Search Department by partial Name
    @Test
    void findByDepartmentNameContainingIgnoreCase_shouldReturnResults() {
        //Arrange
        departmentRepository.save(
                createDepartment("Software Development", "Bangalore")
        );
        departmentRepository.save(
                createDepartment("Software Testing", "Kolkata")
        );
        departmentRepository.save(
                createDepartment("Human Resources", "Delhi")
        );
        //Act
        Page<Department> result = departmentRepository.findByDepartmentNameContainingIgnoreCase(
                "Software", PageRequest.of(0,10)
        );

        //Assert
        assertThat(result.getContent()).hasSize(2);

        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    private Department createDepartment(
            String departmentName,
            String location) {

        Department department = new Department();

        department.setDepartmentName(departmentName);
        department.setLocation(location);

        return department;
    }

}
