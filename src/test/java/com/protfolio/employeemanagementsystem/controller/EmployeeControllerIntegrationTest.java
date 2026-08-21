package com.protfolio.employeemanagementsystem.controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.protfolio.employeemanagementsystem.dto.EmployeeRequestDTO;
import com.protfolio.employeemanagementsystem.entity.Department;
import com.protfolio.employeemanagementsystem.repository.DepartmentRepository;
import com.protfolio.employeemanagementsystem.repository.EmployeeRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmployeeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    private Long departmentId;

    @BeforeEach
    void setUp() {
        employeeRepository.deleteAll();
        departmentRepository.deleteAll();

        Department department = departmentRepository.save(
                Department.builder().name("Engineering").description("Builds the product").build());
        departmentId = department.getId();
    }

    @Test
    void createEmployee_returns201AndPersistsToDatabase() throws Exception {
        EmployeeRequestDTO request = EmployeeRequestDTO.builder()
                .firstName("Meera")
                .lastName("Iyer")
                .email("meera.iyer@example.com")
                .phoneNumber("9876500000")
                .dateOfJoining(LocalDate.of(2024, 1, 15))
                .salary(new BigDecimal("82000.00"))
                .departmentId(departmentId)
                .build();

        mockMvc.perform(post("/api/v1/employees")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email", is("meera.iyer@example.com")))
                .andExpect(jsonPath("$.departmentName", is("Engineering")));

        assertThatEmployeeCountIs(1);
    }

    @Test
    void createEmployee_returns400_whenEmailIsInvalid() throws Exception {
        EmployeeRequestDTO request = EmployeeRequestDTO.builder()
                .firstName("Meera")
                .lastName("Iyer")
                .email("not-an-email")
                .dateOfJoining(LocalDate.of(2024, 1, 15))
                .salary(new BigDecimal("82000.00"))
                .departmentId(departmentId)
                .build();

        mockMvc.perform(post("/api/v1/employees")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    void createEmployee_returns404_whenDepartmentDoesNotExist() throws Exception {
        EmployeeRequestDTO request = EmployeeRequestDTO.builder()
                .firstName("Meera")
                .lastName("Iyer")
                .email("meera.iyer@example.com")
                .dateOfJoining(LocalDate.of(2024, 1, 15))
                .salary(new BigDecimal("82000.00"))
                .departmentId(9999L)
                .build();

        mockMvc.perform(post("/api/v1/employees")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void getEmployee_returns404_whenNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/employees/{id}", 12345))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found with id: 12345"));
    }

    @Test
    void getAllEmployees_returnsPaginatedResults() throws Exception {
        mockMvc.perform(get("/api/v1/employees").param("page", "0").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    private void assertThatEmployeeCountIs(int expected) {
        org.junit.jupiter.api.Assertions.assertEquals(expected, employeeRepository.count());
    }
}
