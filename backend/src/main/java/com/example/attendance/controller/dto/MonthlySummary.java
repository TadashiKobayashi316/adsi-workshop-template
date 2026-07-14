package com.example.attendance.controller.dto;

public record MonthlySummary(
        int totalWorkingDays,
        int presentDays,
        int leaveDays,
        int totalMinutes,
        int totalOvertimeMinutes,
        int totalNightOvertimeMinutes
) {
}
