package com.example.attendance.controller.dto;

import java.time.LocalDate;
import java.util.List;

public record DailyTimeRecordsResponse(
        LocalDate recordDate,
        List<TimeRecordResponse> records
) {
}
