package com.protfolio.employeemanagementsystem.service.impl;


import com.protfolio.employeemanagementsystem.dto.DepartmentDTO;
import com.protfolio.employeemanagementsystem.dto.DepartmentRequestDTO;
import com.protfolio.employeemanagementsystem.entity.Department;
import com.protfolio.employeemanagementsystem.exception.DuplicateResourceException;
import com.protfolio.employeemanagementsystem.exception.ResourceNotFoundException;
import com.protfolio.employeemanagementsystem.repository.DepartmentRepository;
import com.protfolio.employeemanagementsystem.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Override
    @Transactional
    public DepartmentDTO createDepartment(DepartmentRequestDTO request) {
        if (departmentRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("Department '" + request.getName() + "' already exists");
        }
        Department department = Department.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();
        return toDTO(departmentRepository.save(department));
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentDTO getDepartmentById(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Department", id));
        return toDTO(department);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentDTO> getAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public DepartmentDTO updateDepartment(Long id, DepartmentRequestDTO request) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Department", id));

        if (!department.getName().equalsIgnoreCase(request.getName())
                && departmentRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("Department '" + request.getName() + "' already exists");
        }

        department.setName(request.getName());
        department.setDescription(request.getDescription());
        return toDTO(departmentRepository.save(department));
    }

    @Override
    @Transactional
    public void deleteDepartment(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Department", id));
        if (!department.getEmployees().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete department '" + department.getName() + "' - it still has employees assigned to it");
        }
        departmentRepository.delete(department);
    }

    private DepartmentDTO toDTO(Department department) {
        return DepartmentDTO.builder()
                .id(department.getId())
                .name(department.getName())
                .description(department.getDescription())
                .employeeCount(department.getEmployees().size())
                .build();
    }
}
