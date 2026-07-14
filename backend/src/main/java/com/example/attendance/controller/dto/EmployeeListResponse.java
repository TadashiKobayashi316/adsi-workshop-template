package com.example.attendance.controller.dto;

import java.util.List;

public record EmployeeListResponse(
        List<EmployeeResponse> employees,
        long total
) {
}
