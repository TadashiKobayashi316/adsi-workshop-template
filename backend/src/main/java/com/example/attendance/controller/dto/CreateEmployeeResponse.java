package com.example.attendance.controller.dto;

public record CreateEmployeeResponse(
        Long id,
        String employeeCode,
        String name,
        String email,
        String role,
        boolean active,
        String temporaryPassword
) {
}
