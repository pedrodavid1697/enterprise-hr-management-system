package com.example.hr_management_system.controller;

import com.example.hr_management_system.dto.DepartmentRequest;
import com.example.hr_management_system.dto.DepartmentResponse;
import com.example.hr_management_system.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;
    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    //Create API
    @PostMapping
    public ResponseEntity<DepartmentResponse> createDepartment(
            @Valid  @RequestBody DepartmentRequest request) {
        DepartmentResponse createdDepartment = departmentService.createDepartment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdDepartment);
    }


    //Get API
    @GetMapping
    public ResponseEntity<Page<DepartmentResponse>> getAllDepartments(
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "departmentId,asc") String[] sort ) {

        Pageable pageable = createPageable(
                page, size, sort);
        return ResponseEntity.ok(
                departmentService.getAllDepartments(pageable) );
    }


    //Get API with parameter
    @GetMapping("/{departmentId}")
    public ResponseEntity<DepartmentResponse> getDepartmentById(
            @PathVariable("departmentId") Long departmentId) {

        return ResponseEntity.status(HttpStatus.OK).body(departmentService.getDepartmentById
                (departmentId));
    }


    //Update API
    @PutMapping("/{departmentId}")
    public ResponseEntity<DepartmentResponse> updateDepartment(
            @PathVariable("departmentId") Long DepartmentId,
            @Valid  @RequestBody DepartmentRequest request) {

        DepartmentResponse updatedDepartment = departmentService.updateDepartment(DepartmentId, request);

        return ResponseEntity.status(HttpStatus.OK).body(updatedDepartment);
    }


    //Delete API
    @DeleteMapping("/{departmentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDepartment(
            @PathVariable("departmentId") Long departmentId) {

        departmentService.deleteDepartment(departmentId);
    }


    //Search Department API
    @GetMapping("/search")
    public ResponseEntity<Page<DepartmentResponse>> searchDepartment(
            @RequestParam String departmentName, Pageable pageable ) {

        return ResponseEntity.ok(
                departmentService.searchDepartments(departmentName, pageable)
        );
    }


    //Private Helper Method for Pagination
    private Pageable createPageable(
            int page,
            int size,
            String[] sort) {
        if (page<0) {
            throw new IllegalArgumentException("Page cannot be negative");
        }
        if(size < 1 || size > 100) {
            throw new IllegalArgumentException("Size must be between 1 and 100");
        }
        if(sort.length !=2) {
            throw new IllegalArgumentException("Sort must contain field and direction");
        }
        Set<String> allowedFields = Set.of(
                "departmentId",
                "departmentName",
                "location",
                "createdAt" );

        if (!allowedFields.contains(sort[0])) {
            throw new IllegalArgumentException("" +
                    "Invalid sorting field");
        }

        Sort.Direction direction =Sort.Direction.fromString(sort[1]);

        return PageRequest.of(page, size, Sort.by(direction, sort[0])
        );
    }
}
