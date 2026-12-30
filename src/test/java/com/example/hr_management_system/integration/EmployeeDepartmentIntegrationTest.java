package com.example.hr_management_system.integration;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;


import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@WithMockUser(roles = "ADMIN")
public class EmployeeDepartmentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:18")
                    .withDatabaseName("hr_integration_test")
                    .withUsername("test_user")
                    .withPassword("test_password");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    //Create Department
    @Test
    void employeeLifecycle_shouldWorkSuccessfully() throws Exception {
        //Step:1 Create Department
        String departmentRequest = """
                {
                "departmentName": "Engineering",
                "location": "Kolkata"
                }
                """;

        String departmentResponse = mockMvc.perform(
                post("/api/departments")
                        .with(adminJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(departmentRequest)
        )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        //Step: 2 Extract Department ID
        JsonNode departmentJson = objectMapper.readTree(departmentResponse);
        Long departmentId = departmentJson.path("departmentId").asLong();
        assertTrue(departmentId > 0);

        //Step: 3 Create Employee
        String employeeRequest = """
                {
                "name": "David Pedro",
                "email": "davidpedro@example.com",
                "salary": 50000.00,
                "joiningDate": "2026-12-22",
                "employmentStatus": "ACTIVE",
                "departmentId": %d
                }
                """.formatted(departmentId);

        String employeeResponse = mockMvc.perform(
                post("/api/employees")
                        .with(adminJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeRequest)
        )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        //Step: 4 Extract Employee ID
        JsonNode employeeJson = objectMapper.readTree(employeeResponse);
        Long employeeId = employeeJson.path("employeeId").asLong();
        assertTrue(employeeId > 0);

        //Step: 5 Retrieve Employee
        mockMvc.perform(
                        get("/api/employees/{id}", employeeId)
                                .with(adminJwt())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeName").value("David Pedro"))
                .andExpect(jsonPath("$.email").value("davidpedro@example.com"));



        // STEP 6: Update Employee

        String updateRequest = """
            {
                "name": "David Pedro Updated",
                "email": "david.updated@example.com",
                "salary": 60000.00,
                "joiningDate": "2026-12-22",
                "employmentStatus": "ACTIVE",
                "departmentId": %d
            }
            """.formatted(departmentId);

        mockMvc.perform(
                        put("/api/employees/{id}", employeeId)
                                .with(adminJwt())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(updateRequest)
                )
                .andExpect(status().isOk());

        // STEP 7: Change Employment Status

        String statusRequest = """
            {
                "status": "INACTIVE"
            }
            """;

        mockMvc.perform(
                        patch("/api/employees/{id}/employmentStatus", employeeId)
                                .with(adminJwt())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(statusRequest)
                )
                .andExpect(status().isOk());

        // STEP 8: Search Employee

        mockMvc.perform(
                        get("/api/employees/search")
                                .param("name", "David")
                                .param("page", "0")
                                .param("size", "10")
                                .with(adminJwt())
                )
                .andExpect(status().isOk());


        // STEP 9: Delete Employee

        mockMvc.perform(
                        delete("/api/employees/{id}", employeeId)
                                .with(adminJwt())
                )
                .andExpect(status().isNoContent());

        // STEP 10: Verify Employee Does Not Exist

        mockMvc.perform(
                        get("/api/employees/{id}", employeeId)
                                .with(adminJwt())
                )
                .andExpect(status().isNotFound());


        // STEP 11: Delete Department

        mockMvc.perform(
                        delete("/api/departments/{id}", departmentId)
                                .with(adminJwt())
                )
                .andExpect(status().isNoContent());

    }

    private static RequestPostProcessor adminJwt() {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }


}
