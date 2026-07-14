package com.example.attendance.controller.dto;

import java.math.BigDecimal;
import java.util.Map;

public record EmployeeLeaveSummary(
        Long id,
        String name,
        Map<String, BigDecimal> paidLeave,
        Map<String, BigDecimal> specialLeave
) {
}
