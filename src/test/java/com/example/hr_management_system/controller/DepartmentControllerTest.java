package com.example.hr_management_system.controller;

import com.example.hr_management_system.dto.DepartmentRequest;
import com.example.hr_management_system.dto.DepartmentResponse;
import com.example.hr_management_system.exception.DepartmentNotFoundException;
import com.example.hr_management_system.exception.DepartmentHasEmployeesException;
import com.example.hr_management_system.exception.GlobalExceptionHandler;
import com.example.hr_management_system.service.DepartmentService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.http.MediaType;

import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import org.springframework.security.test.context.support.WithMockUser;

import static org.springframework.security.test.web.servlet.request
        .SecurityMockMvcRequestPostProcessors.csrf;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


@WebMvcTest(DepartmentController.class)
@Import(GlobalExceptionHandler.class)
@WithMockUser(username = "testuser", roles = {"ADMIN"})
public class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DepartmentService departmentService;


    @Test
    void createDepartmentWithReturns201() throws Exception {
        DepartmentResponse response = new DepartmentResponse(
                10L,
                "Engineering",
                "Kolkata",
                LocalDateTime.now() );

        when(departmentService.createDepartment(any(DepartmentRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/departments")
                        .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                        "departmentName": "Engineering",
                        "location": "Kolkata"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.departmentId").value(10))
                .andExpect(jsonPath("$.departmentName").value("Engineering"))
                .andExpect(jsonPath("$.location").value("Kolkata"));

    }


    @Test
    void createDepartmentWithReturns400() throws Exception {
        DepartmentResponse response = new DepartmentResponse (
                10L,
                "  ",
                "Bangalore",
                LocalDateTime.now() );

//        when(departmentService.createDepartment(any(DepartmentRequest.class)))
//                .thenReturn(response);

        mockMvc.perform(post("/api/departments")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                        "departmentName": "  ",
                        "location": "Bangalore"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

    }

    @Test
    void getDepartmentByIdWithReturns200() throws Exception {
        DepartmentResponse response = new DepartmentResponse(
                10L,
                "IT",
                "Hyderabad",
                LocalDateTime.now() );

        when(departmentService.getDepartmentById(10L))
                .thenReturn(response);

        mockMvc.perform(get("/api/departments/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.departmentId").value(10))
                .andExpect(jsonPath("$.departmentName").value("IT"))
                .andExpect(jsonPath("$.location").value("Hyderabad"));

    }

    //TEST : 4 Get Department That does not exist
    @Test
    void getDepartmentById_WhenMissing_shouldReturn404() throws Exception {

        when(departmentService.getDepartmentById(99L))
                .thenThrow(new DepartmentNotFoundException(
                        "Department not found with Id: 99"
                        ) );

        mockMvc.perform(get("/api/departments/99"))
                .andExpect(status().isNotFound());

    }

    //Test : 5 Update Department Successfully
    @Test
    void updateDepartment_shouldReturn200() throws Exception {

        DepartmentRequest request = new DepartmentRequest(
                "Software Development",
                "Bangalore" );

        DepartmentResponse response = new DepartmentResponse(
                10L,
                "Software Development",
                "Bangalore",
                LocalDateTime.now() );

        when(departmentService.updateDepartment(eq(10L),
                any(DepartmentRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/departments/10")
                        .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.departmentId").value(10))
                .andExpect(jsonPath("$.departmentName").value("Software Development"))
                .andExpect(jsonPath("$.location").value("Bangalore"));

    }

    //Test : 6 Delete Department Successfully
    @Test
    void deleteDepartment_shouldReturn200() throws Exception {
        mockMvc.perform(delete("/api/departments/10")
                        .with(csrf()) )
                .andExpect(status().isNoContent());
        verify(departmentService).deleteDepartment(10L);
    }

    //Test : 7 Delete Department Having Assigned Employees
    @Test
    void deleteDepartment_whenEmployeeAssigned_shouldReturn409() throws Exception {

        doThrow(
                new DepartmentHasEmployeesException(
                        "Cannot delete department because employees are assigned"
                )).when(departmentService).deleteDepartment(10L);

        mockMvc.perform(delete("/api/departments/10")
                        .with(csrf()) )
                .andExpect(status().isConflict());

        verify(departmentService).deleteDepartment(10L);
    }


}
