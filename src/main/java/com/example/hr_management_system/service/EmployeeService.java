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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    //SLF4J injecting for logging
    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);

    //Constructor and injecting repository
    public EmployeeService(EmployeeRepository employeeRepository, DepartmentRepository departmentRepository  ) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    //Convert Entity into DTO
    private EmployeeResponse mapToResponse(Employee employee) {
        Department department = employee.getDepartment();
        return new EmployeeResponse(
                employee.getEmployeeId(),
                employee.getEmployeeName(),
                employee.getEmail(),
                employee.getSalary(),
                employee.getJoiningDate(),
                employee.getEmploymentStatus(),
                department == null ? null : department.getDepartmentId(),
                department == null ? null : department.getDepartmentName()
        );
    }

    //Create Employees
    @Transactional
    public EmployeeResponse createEmployee(EmployeeRequest request) {

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        checkEmail(email);

        Department department = validateDepartment(request.departmentId());

        Employee employee = new Employee();

        employee.setEmployeeName(request.name().trim());
        employee.setEmail(email);
        employee.setSalary(request.salary());
        employee.setEmploymentStatus(request.employmentStatus());
        employee.setDepartment(department);

        logger.info("Employee creation requested"); //logging for request
        Employee savedEmployee = employeeRepository.save(employee);
        logger.info("Employee created successfully. ID: {} ", savedEmployee.getEmployeeId());

        return mapToResponse(savedEmployee);
    }

    //Get Employee By ID
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long employeeId) {

        validateEmployeeId(employeeId);
        Employee employee = employeeRepository.findById(employeeId).orElseThrow(() ->
        {
            logger.warn("Employee not found. ID: {}", employeeId);

            return new EmployeeNotFoundException("Employee Id not found ");
        });

        logger.info("Retrieving employee with ID: {} ", employee.getEmployeeId());
        return mapToResponse(employee);
    }

    //Get All Employees
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getAllEmployees(Pageable pageable) {

        logger.info("Fetching employees using pagination ");

        return employeeRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    //Update Employee By ID
    @Transactional
    public EmployeeResponse updateEmployee(Long employeeId, EmployeeRequest request) {

        validateEmployeeId(employeeId);

        Employee employee = employeeRepository.findById(employeeId).orElseThrow (() ->
                new EmployeeNotFoundException("Employee id not found " + employeeId ));

        logger.warn("Employee not found. ID: {}",employeeId);

        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (employeeRepository.existsByEmailIgnoreCaseAndEmployeeIdNot(email, employeeId)) {

            throw new DuplicateEmailException("Email already belongs to another employee");
        }

        Department department = validateDepartment(request.departmentId());

        employee.setEmployeeName(request.name().trim());
        employee.setEmail(email);
        employee.setSalary(request.salary());
        employee.setEmploymentStatus(request.employmentStatus());
        employee.setDepartment(department);

        logger.info("Employee update requested");
        Employee savedEmployee = employeeRepository.save(employee);
        logger.info("Employee updated successfully. ID: {} ", savedEmployee.getEmployeeId());
        return mapToResponse(savedEmployee);
    }

    //Delete Employee By ID
    @Transactional
    public void deleteEmployee(Long employeeId) {
        validateEmployeeId(employeeId);

        if (!employeeRepository.existsById(employeeId)) {
            logger.warn("Employee not found. ID: {}",employeeId);
            throw new EmployeeNotFoundException("Employee Id not found " + employeeId);
        }

        logger.info("Employee deletion requested");
        employeeRepository.deleteById(employeeId);
        logger.info("Employee deleted successfully. ID: {} ", employeeId);
    }


    //Check Duplicate Email
    public void checkEmail(String email) {
        if (email!=null  && employeeRepository.existsByEmailIgnoreCase(email.trim() ))
        {
            logger.warn("Email not found. ID: {}",email);
            throw new DuplicateEmailException("Email already exists: " +email);
        }
    }

    //Assign Employee to Department-validate before assignment
    //Validate department
    @Transactional
    public Department validateDepartment(Long departmentId) {
        if (departmentId == null || departmentId <=0) {
               throw new IllegalArgumentException("Department Id must not be null");
        }
        Department department = departmentRepository.findById(departmentId).orElseThrow(() ->
                new DepartmentNotFoundException("Department Id not found " + departmentId));

        return department;
    }

    //Assign department to Employee
    @Transactional
    public EmployeeResponse assignDepartment(Long employeeId, Long departmentId) {
        validateEmployeeId(employeeId);

        Employee employee = employeeRepository.findById(employeeId).orElseThrow(() ->
                new EmployeeNotFoundException("Employee Id not found : "+ employeeId));
        logger.warn("Employee not found. ID: {}",employeeId);

        Department department = validateDepartment(departmentId);
        employee.setDepartment(department);

        logger.info("department assignment requested");
        Employee savedEmployee = employeeRepository.save(employee);
        logger.info("Employee assignment successfully. ID: {} ", savedEmployee.getEmployeeId());
        return mapToResponse(savedEmployee);
    }

    //Update Employment Status
    @Transactional
    public EmployeeResponse updateEmploymentStatus(Long employeeId, String employmentStatus) {
        validateEmployeeId(employeeId);


        if (employmentStatus == null ) {
            throw new IllegalArgumentException("Employment status must not be null");
        }

        Employee employee = employeeRepository.findById(employeeId).orElseThrow(()->
                new EmployeeNotFoundException("Employee id not found: "+employeeId));
        logger.warn("Employee not found. ID: {}",employeeId);

        employee.setEmploymentStatus(employmentStatus);

        logger.info("Employee Status update requested");
        Employee savedEmployee = employeeRepository.save(employee);
        logger.info("Employee status updated successfully. ID: {} ", savedEmployee.getEmployeeId());

        return mapToResponse(savedEmployee);
    }

    //MyProfile Search
    public EmployeeResponse getMyProfile(String email) {
        Employee employee = employeeRepository.findByEmailIgnoreCase(email)
                .orElseThrow(()->
                        new EmployeeNotFoundException("Employee profile not found") );
        return mapToResponse(employee);
    }

    //Implement Search
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> searchEmployees(String name, Pageable pageable) {
        return employeeRepository.findByEmployeeNameContainingIgnoreCase(name, pageable)
                .map(this::mapToResponse);
    }

    private void validateEmployeeId(Long employeeId) {

        if (employeeId == null || employeeId <= 0) {

            throw new IllegalArgumentException(
                    "Employee ID must be greater than zero"
            );
        }
    }



}
