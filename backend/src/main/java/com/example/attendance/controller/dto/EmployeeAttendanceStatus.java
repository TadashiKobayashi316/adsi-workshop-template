package com.example.attendance.controller.dto;

public record EmployeeAttendanceStatus(
        Long id,
        String name,
        String status,
        String clockIn,
        String leaveType
) {
}
