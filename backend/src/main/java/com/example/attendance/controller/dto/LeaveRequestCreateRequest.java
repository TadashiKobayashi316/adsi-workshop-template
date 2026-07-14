package com.example.attendance.controller.dto;

import com.example.attendance.domain.enums.LeaveType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record LeaveRequestCreateRequest(
        @NotNull LeaveType leaveType,
        @NotNull LocalDate leaveDate,
        String reason
) {
}
