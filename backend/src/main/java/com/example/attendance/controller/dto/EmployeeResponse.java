package com.example.attendance.controller.dto;

import com.example.attendance.domain.model.Employee;

public record EmployeeResponse(
        Long id,
        String employeeCode,
        String name,
        String email,
        String role,
        boolean active,
        Long version
) {
    public static EmployeeResponse from(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getName(),
                employee.getEmail(),
                employee.getRole().name(),
                employee.isActive(),
                employee.getVersion()
        );
    }
}
