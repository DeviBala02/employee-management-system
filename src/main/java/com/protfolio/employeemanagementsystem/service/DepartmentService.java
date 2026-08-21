package com.protfolio.employeemanagementsystem.service;

import com.protfolio.employeemanagementsystem.dto.DepartmentDTO;
import com.protfolio.employeemanagementsystem.dto.DepartmentRequestDTO;

import java.util.List;

public interface DepartmentService {
    DepartmentDTO createDepartment(DepartmentRequestDTO request);
    DepartmentDTO getDepartmentById(Long id);
    List<DepartmentDTO> getAllDepartments();
    DepartmentDTO updateDepartment(Long id, DepartmentRequestDTO request);
    void deleteDepartment(Long id);
}
