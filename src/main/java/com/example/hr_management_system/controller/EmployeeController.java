package com.example.hr_management_system.controller;

import com.example.hr_management_system.dto.EmployeeRequest;
import com.example.hr_management_system.dto.EmployeeResponse;
import com.example.hr_management_system.dto.UpdateEmployeeStatusRequest;
import com.example.hr_management_system.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    //Create API
    @PostMapping
    public ResponseEntity<EmployeeResponse> createEmployee(
            @Valid  @RequestBody EmployeeRequest employeeRequest) {
        EmployeeResponse createdEmployee = employeeService.createEmployee(employeeRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdEmployee);

    }

    //Get API
    @GetMapping
    public ResponseEntity<Page<EmployeeResponse>> getAllEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "employeeId,asc") String[] sort ) {

        Pageable pageable = createPageable(page, size, sort);

        return ResponseEntity.ok(
                employeeService.getAllEmployees(pageable) );
    }

    //Get API with Parameter
    @GetMapping("/{employeeId}")
    public ResponseEntity<EmployeeResponse> getEmployeeById(
            @PathVariable("employeeId") Long employeeId ) {
        return ResponseEntity.status(HttpStatus.OK).body(employeeService.getEmployeeById(employeeId));
    }

    //Update API
    @PutMapping("/{employeeId}")
    public ResponseEntity<EmployeeResponse> updateEmployee(
            @PathVariable("employeeId") Long employeeId,
            @Valid  @RequestBody EmployeeRequest employeeRequest ) {

        EmployeeResponse updatedEmployee = employeeService.updateEmployee(employeeId, employeeRequest);

        return ResponseEntity.status(HttpStatus.OK).body(updatedEmployee);
    }

    //Delete API
    @DeleteMapping("/{employeeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(
            @PathVariable("employeeId") Long employeeId ) {

        employeeService.deleteEmployee(employeeId);
    }

    //Update Status API
    @PatchMapping("/{employeeId}/employmentStatus")
    public ResponseEntity<EmployeeResponse> updateStatus(
            @PathVariable("employeeId") Long employeeId,
            @Valid @RequestBody UpdateEmployeeStatusRequest updateEmployeeStatusRequest )  {
        EmployeeResponse updated = employeeService.updateEmploymentStatus(employeeId, updateEmployeeStatusRequest.status());

        return ResponseEntity.status(HttpStatus.OK).body(updated);
    }

    //Employee Searching API
    @GetMapping("/search")
    public ResponseEntity<Page<EmployeeResponse>> searchEmployees(
            @RequestParam String name, Pageable pageable ) {
        return ResponseEntity.ok(employeeService.searchEmployees(name, pageable));
    }

    //My Profile
    @GetMapping("/me")
    public ResponseEntity<EmployeeResponse> getMyProfile(
            Authentication authentication ) {
        EmployeeResponse response = employeeService.getMyProfile(authentication.getName());
        return ResponseEntity.ok(response);
    }

    //Private Helper Method for Pagination
    private Pageable createPageable(
            int page,
            int size,
            String[] sort ) {
        if (page < 0) {
            throw new IllegalArgumentException("Page cannot be negative");
        }
        if(size <1 || size > 100 ) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }
        if(sort.length !=2) {
            throw new IllegalArgumentException("Sort must contain field and direction");
        }
        Set<String> allowedFields = Set.of(
                "employeeId",
                "employeeName",
                "salary",
                "joiningDate",
                "employmentStatus" );

        if(!allowedFields.contains(sort[0])) {
            throw new IllegalArgumentException("Invalid sort field");
        }

        Sort.Direction direction = Sort.Direction.fromString(sort[1]);

        return PageRequest.of(page, size, Sort.by(direction, sort[0])
        );
    }


}
