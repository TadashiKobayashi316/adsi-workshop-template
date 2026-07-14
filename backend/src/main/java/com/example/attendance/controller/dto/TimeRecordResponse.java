package com.example.attendance.controller.dto;

import com.example.attendance.domain.enums.ClockType;
import com.example.attendance.domain.model.TimeRecord;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TimeRecordResponse(
        Long id,
        Long employeeId,
        ClockType clockType,
        LocalDateTime clockTime,
        LocalDate recordDate,
        String note
) {
    public static TimeRecordResponse from(TimeRecord entity) {
        return new TimeRecordResponse(
                entity.getId(),
                entity.getEmployeeId(),
                entity.getClockType(),
                entity.getClockTime(),
                entity.getRecordDate(),
                entity.getNote()
        );
    }
}
