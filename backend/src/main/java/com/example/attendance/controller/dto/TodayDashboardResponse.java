package com.example.attendance.controller.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record TodayDashboardResponse(
        LocalDate date,
        Map<String, Integer> summary,
        List<EmployeeAttendanceStatus> employees
) {
}
