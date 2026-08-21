package com.protfolio.employeemanagementsystem.repository;


import com.protfolio.employeemanagementsystem.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee,Long> {
    Optional<Employee> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);

    Page<Employee> findByDepartmentId(Long departmentId, Pageable pageable);
    Page<Employee> findByLastNameContainingIgnoreCase(String lastname, Pageable pageable);
}
