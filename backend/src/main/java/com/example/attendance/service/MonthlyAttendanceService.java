package com.example.attendance.service;

import com.example.attendance.controller.dto.MonthlyAttendanceResponse;

public interface MonthlyAttendanceService {

    MonthlyAttendanceResponse getMonthlyAttendance(Long employeeId, int year, int month);

    String generateCsv(Long employeeId, int year, int month);
}
