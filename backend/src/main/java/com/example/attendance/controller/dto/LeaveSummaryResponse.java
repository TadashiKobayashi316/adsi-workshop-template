package com.example.attendance.controller.dto;

import java.util.List;

public record LeaveSummaryResponse(
        int fiscalYear,
        List<EmployeeLeaveSummary> employees
) {
}
