package com.protfolio.employeemanagementsystem.service;
import com.protfolio.employeemanagementsystem.dto.EmployeeRequestDTO;
import com.protfolio.employeemanagementsystem.dto.EmployeeResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmployeeService {

    EmployeeResponseDTO createEmployee(EmployeeRequestDTO request);

    EmployeeResponseDTO getEmployeeById(Long id);

    Page<EmployeeResponseDTO> getAllEmployees(Pageable pageable);

    Page<EmployeeResponseDTO> getEmployeesByDepartment(Long departmentId, Pageable pageable);

    Page<EmployeeResponseDTO> searchByLastName(String lastName, Pageable pageable);

    EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO request);

    void deleteEmployee(Long id);
}

