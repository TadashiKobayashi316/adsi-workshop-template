package com.example.attendance.controller.dto;

import java.util.List;

public record MonthlyAttendanceResponse(
        int year,
        int month,
        List<DailyAttendanceRow> days,
        MonthlySummary summary
) {
}
