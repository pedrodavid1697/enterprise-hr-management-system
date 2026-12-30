package com.example.hr_management_system.service;

import com.example.hr_management_system.dto.DepartmentRequest;
import com.example.hr_management_system.dto.DepartmentResponse;
import com.example.hr_management_system.entity.Department;
import com.example.hr_management_system.exception.DepartmentHasEmployeesException;
import com.example.hr_management_system.exception.DepartmentNotFoundException;
import com.example.hr_management_system.exception.DuplicateDepartmentException;
import com.example.hr_management_system.repository.DepartmentRepository;
import com.example.hr_management_system.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    //SLF4J - capturing logging
    private static final Logger logger = LoggerFactory.getLogger(DepartmentService.class);

    //Constructor and injecting Repository
    public DepartmentService(DepartmentRepository departmentRepository, EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    //Convert into dto
    public DepartmentResponse mapToResponse(Department department) {
        return new DepartmentResponse(
                department.getDepartmentId(),
                department.getDepartmentName(),
                department.getLocation(),
                department.getCreatedAt()
        );
    }


    //Create Department also prevent duplicate
    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        //validate department
        if(departmentRepository.existsByDepartmentNameIgnoreCase(request.departmentName())) {
            throw new DuplicateDepartmentException("Department already exists" + request.departmentName());
        }

        //create Department
        Department department = new Department();
        department.setDepartmentName(request.departmentName());
        department.setLocation(request.location());

        logger.info("department creation requested");
        Department savedDepartment = departmentRepository.save(department);
        logger.info("Department created successfully : {}", savedDepartment);
        return mapToResponse(savedDepartment);
    }

    //Get Department By ID
    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentById(Long departmentId) {
        Department department = departmentRepository.findById(departmentId).orElseThrow(()->
        {
            logger.warn("Department id not found. ID: {}", departmentId);
            return new DepartmentNotFoundException("department id not found");
        });

        logger.info("department retrieving successfully : {}", departmentId);
        return mapToResponse(department);
    }

    //Get all Department
    @Transactional(readOnly = true)
    public Page<DepartmentResponse> getAllDepartments(Pageable pageable) {
        logger.info("Fetching departments using pagination");
        return departmentRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    //Update Department by ID
    @Transactional
    public DepartmentResponse updateDepartment(Long departmentId, DepartmentRequest request) {
        Department department = departmentRepository.findById(departmentId).orElseThrow(() ->
                new DepartmentNotFoundException("department id not found :" +departmentId));
        logger.warn("department id not found. ID: {}", departmentId);

        //Validate Department duplication
        if(departmentRepository.existsByDepartmentNameIgnoreCaseAndDepartmentIdNot(
                request.departmentName(), departmentId)) {
            logger.warn("Duplicate department id found. ID: {}", departmentId);
            throw new DuplicateDepartmentException("Department already exists " + request.departmentName());
        }

        department.setDepartmentName(request.departmentName());
        department.setLocation(request.location());

        logger.info("department update requested");
        Department savedDepartment = departmentRepository.save(department);
        logger.info("Department updated successfully : {}", savedDepartment);

        return mapToResponse(savedDepartment);
    }

    //Delete Department also prevent department if employee assigned to it
    @Transactional
    public void deleteDepartment(Long departmentId) {
        if(departmentId == null || departmentId<=0  ) {
            throw new IllegalArgumentException("department id must greater than zero");
        }
        Department department = departmentRepository.findById(departmentId).orElseThrow(() ->
        {
            logger.warn("Department id not found. ID: {}", departmentId);
                return new DepartmentNotFoundException("department id not found :"+departmentId);
        });


        boolean hasEmployee = employeeRepository.existsByDepartment_DepartmentId(departmentId);
        if(hasEmployee) {
            logger.info("Employee assigned to department. ID:{}", departmentId);
            throw new DepartmentHasEmployeesException("Employee assigned to department: "+departmentId);
        }

        departmentRepository.delete(department);
        logger.info("Department deleted successfully : {}", departmentId);
    }


    //Implement Search
    @Transactional(readOnly = true)
    public Page<DepartmentResponse> searchDepartments(String departmentName, Pageable pageable) {

        return departmentRepository.findByDepartmentNameContainingIgnoreCase(departmentName, pageable)
                .map(this::mapToResponse);
    }

}
