package com.example.attendance.controller.dto;

import java.time.LocalDate;

public record WorkingTimeResponse(
        LocalDate recordDate,
        int totalMinutes,
        int regularMinutes,
        int overtimeMinutes,
        int nightOvertimeMinutes,
        int breakMinutes
) {
}
