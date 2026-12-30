package com.example.hr_management_system.repository;

import com.example.hr_management_system.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndEmployeeIdNot(
            String email, Long employeeId );

    boolean existsByDepartment_DepartmentId(Long departmentId);

    Page<Employee> findByEmployeeNameContainingIgnoreCase(
            String employeeName, Pageable pageable);

    Page<Employee> findByDepartment_DepartmentId(
            Long departmentId, Pageable pageable );
    Optional<Employee> findByEmailIgnoreCase(String email);
}
