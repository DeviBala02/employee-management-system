package com.protfolio.employeemanagementsystem.service;

import com.protfolio.employeemanagementsystem.dto.EmployeeRequestDTO;
import com.protfolio.employeemanagementsystem.dto.EmployeeResponseDTO;
import com.protfolio.employeemanagementsystem.entity.Department;
import com.protfolio.employeemanagementsystem.entity.Employee;
import com.protfolio.employeemanagementsystem.exception.DuplicateResourceException;
import com.protfolio.employeemanagementsystem.exception.ResourceNotFoundException;
import com.protfolio.employeemanagementsystem.repository.DepartmentRepository;
import com.protfolio.employeemanagementsystem.repository.EmployeeRepository;
import com.protfolio.employeemanagementsystem.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Department department;
    private Employee employee;
    private EmployeeRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        department = Department.builder().id(1L).name("Engineering").build();

        employee = Employee.builder()
                .id(100L)
                .firstName("Asha")
                .lastName("Rao")
                .email("asha.rao@example.com")
                .phoneNumber("9876543210")
                .dateOfJoining(LocalDate.of(2023, 6, 1))
                .salary(new BigDecimal("75000.00"))
                .department(department)
                .build();

        requestDTO = EmployeeRequestDTO.builder()
                .firstName("Asha")
                .lastName("Rao")
                .email("asha.rao@example.com")
                .phoneNumber("9876543210")
                .dateOfJoining(LocalDate.of(2023, 6, 1))
                .salary(new BigDecimal("75000.00"))
                .departmentId(1L)
                .build();
    }

    @Test
    void createEmployee_savesAndReturnsEmployee_whenEmailIsUnique() {
        when(employeeRepository.existsByEmailIgnoreCase(requestDTO.getEmail())).thenReturn(false);
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        EmployeeResponseDTO result = employeeService.createEmployee(requestDTO);

        assertThat(result.getId()).isEqualTo(100L);
        assertThat(result.getEmail()).isEqualTo("asha.rao@example.com");
        assertThat(result.getDepartmentName()).isEqualTo("Engineering");
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void createEmployee_throwsDuplicateResourceException_whenEmailAlreadyExists() {
        when(employeeRepository.existsByEmailIgnoreCase(requestDTO.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> employeeService.createEmployee(requestDTO))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void createEmployee_throwsResourceNotFoundException_whenDepartmentDoesNotExist() {
        when(employeeRepository.existsByEmailIgnoreCase(requestDTO.getEmail())).thenReturn(false);
        when(departmentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.createEmployee(requestDTO))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Department");
    }

    @Test
    void getEmployeeById_returnsEmployee_whenFound() {
        when(employeeRepository.findById(100L)).thenReturn(Optional.of(employee));

        EmployeeResponseDTO result = employeeService.getEmployeeById(100L);

        assertThat(result.getFirstName()).isEqualTo("Asha");
    }

    @Test
    void getEmployeeById_throwsResourceNotFoundException_whenMissing() {
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getEmployeeById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void deleteEmployee_deletes_whenExists() {
        when(employeeRepository.existsById(100L)).thenReturn(true);

        employeeService.deleteEmployee(100L);

        verify(employeeRepository, times(1)).deleteById(100L);
    }

    @Test
    void deleteEmployee_throwsResourceNotFoundException_whenMissing() {
        when(employeeRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> employeeService.deleteEmployee(999L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(employeeRepository, never()).deleteById(any());
    }
}

