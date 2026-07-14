package com.example.attendance.controller.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record TimeRecordUpdateRequest(
        @NotNull LocalDateTime clockTime,
        String note,
        @NotNull Long version
) {
}
