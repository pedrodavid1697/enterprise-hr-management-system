package com.example.hr_management_system.controller;


import com.example.hr_management_system.dto.EmployeeRequest;
import com.example.hr_management_system.dto.EmployeeResponse;
import com.example.hr_management_system.exception.GlobalExceptionHandler;
import com.example.hr_management_system.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.autoconfigure.WebMvcProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(EmployeeController.class)
@Import(GlobalExceptionHandler.class)
@WithMockUser(username = "testuser", roles = {"ADMIN"})
public class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    @Test
    void createEmployeeReturns201() throws Exception {
        EmployeeResponse response = new EmployeeResponse(
                101L,
                "David Pedro",
                "david@company.com",
                new BigDecimal("50000"),
                LocalDate.now(),
                "ACTIVE",
                10L,
                "Engineering" );

        when(employeeService.createEmployee(any(EmployeeRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/employees")
                        .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                        "name": "David Pedro",
                        "email": "david@company.com",
                        "salary": "50000",
                        "joiningDate": "2026-12-22",
                        "employmentStatus":"ACTIVE",
                        "departmentId": 10
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeId").value(101))
                .andExpect(jsonPath("$.employeeName").value("David Pedro"))
                .andExpect(jsonPath("$.email").value("david@company.com"))
                .andExpect(jsonPath("$.departmentName").value("Engineering"));


    }

    @Test
    void createEmployeeWithInvalidEmailReturns400() throws Exception {
        mockMvc.perform(post("/api/employees")
                        .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                        "name": "David Pedro",
                        "email": "Invalid-email",
                        "salary": "50000",
                        "joiningDate": "2026-12-22",
                        "employmentStatus": "ACTIVE",
                        "departmentId": 10
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
