package com.example.attendance.domain.repository;

import com.example.attendance.domain.enums.Role;
import com.example.attendance.domain.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmail(String email);

    Optional<Employee> findByEmployeeCode(String employeeCode);

    long countByRoleAndActiveTrue(Role role);
}
