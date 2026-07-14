package com.example.attendance.controller.dto;

import java.time.LocalDate;

public record DailyAttendanceRow(
        LocalDate date,
        String clockIn,
        String clockOut,
        int totalMinutes,
        int overtimeMinutes,
        String status
) {
}
