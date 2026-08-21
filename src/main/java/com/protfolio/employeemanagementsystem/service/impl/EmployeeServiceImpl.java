package com.protfolio.employeemanagementsystem.service.impl;


import com.protfolio.employeemanagementsystem.dto.EmployeeRequestDTO;
import com.protfolio.employeemanagementsystem.dto.EmployeeResponseDTO;
import com.protfolio.employeemanagementsystem.entity.Department;
import com.protfolio.employeemanagementsystem.entity.Employee;
import com.protfolio.employeemanagementsystem.exception.DuplicateResourceException;
import com.protfolio.employeemanagementsystem.exception.ResourceNotFoundException;
import com.protfolio.employeemanagementsystem.repository.DepartmentRepository;
import com.protfolio.employeemanagementsystem.repository.EmployeeRepository;
import com.protfolio.employeemanagementsystem.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    @Override
    @Transactional
    public EmployeeResponseDTO createEmployee(EmployeeRequestDTO request) {
        if(employeeRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new DuplicateResourceException("An employee with email '" + request.getEmail() + "' already exists");
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Department", request.getDepartmentId()));

        Employee employee = Employee.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .dateOfJoining(request.getDateOfJoining())
                .salary(request.getSalary())
                .department(department)
                .build();

        Employee saved = employeeRepository.save(employee);
        return toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true) //Hibernate skips dirty checking here
    public EmployeeResponseDTO getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Employee", id));
        return toResponseDTO(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponseDTO> getAllEmployees(Pageable pageable) {
        return employeeRepository.findAll(pageable).map(this::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponseDTO> getEmployeesByDepartment(Long departmentId, Pageable pageable) {
        if (!departmentRepository.existsById(departmentId)) {
            throw ResourceNotFoundException.forEntity("Department", departmentId);
        }
        return employeeRepository.findByDepartmentId(departmentId, pageable).map(this::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponseDTO> searchByLastName(String lastName, Pageable pageable) {
        return employeeRepository.findByLastNameContainingIgnoreCase(lastName, pageable).map(this::toResponseDTO);
    }

    @Override
    @Transactional
    public EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO request) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Employee", id));

        if (!employee.getEmail().equalsIgnoreCase(request.getEmail())
                && employeeRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new DuplicateResourceException("An employee with email '" + request.getEmail() + "' already exists");
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Department", request.getDepartmentId()));

        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
        employee.setPhoneNumber(request.getPhoneNumber());
        employee.setDateOfJoining(request.getDateOfJoining());
        employee.setSalary(request.getSalary());
        employee.setDepartment(department);

        Employee updated = employeeRepository.save(employee);
        return toResponseDTO(updated);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw ResourceNotFoundException.forEntity("Employee", id);
        }
        employeeRepository.deleteById(id);
    }

    private EmployeeResponseDTO toResponseDTO(Employee employee) {
        return EmployeeResponseDTO.builder()
                .id(employee.getId())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .email(employee.getEmail())
                .phoneNumber(employee.getPhoneNumber())
                .dateOfJoining(employee.getDateOfJoining())
                .salary(employee.getSalary())
                .departmentId(employee.getDepartment().getId())
                .departmentName(employee.getDepartment().getName())
                .build();
    }
}
