package com.example.attendance.controller.dto;

public record LoginResponse(
        String token,
        EmployeeDto employee
) {
    public record EmployeeDto(
            Long id,
            String employeeCode,
            String name,
            String email,
            String role
    ) {
    }
}
